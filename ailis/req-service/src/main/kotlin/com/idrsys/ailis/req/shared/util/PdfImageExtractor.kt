package com.idrsys.ailis.req.shared.util

import com.idrsys.ailis.req.shared.exception.DocumentImageExtractException
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.pdfbox.Loader
import org.apache.pdfbox.cos.COSName
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDResources
import org.apache.pdfbox.pdmodel.graphics.form.PDFormXObject
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject
import org.apache.pdfbox.rendering.PDFRenderer
import org.springframework.stereotype.Component
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO

private val logger = KotlinLogging.logger {}

/**
 * 추출된 이미지.
 */
data class ExtractedImage(
    val bytes: ByteArray,
    val contentType: String
) {
    // ByteArray 를 가진 data class 의 equals/hashCode 는 참조 비교라 오해를 부른다.
    // 이 클래스는 값 비교를 하지 않으므로 명시적으로 재정의해 혼동을 막는다.
    override fun equals(other: Any?): Boolean = this === other
    override fun hashCode(): Int = System.identityHashCode(this)
}

/**
 * PDF 첫 페이지에서 이미지를 뽑아낸다.
 *
 * 왜 필요한가
 *   LIMS 가 S3 에 올리는 의뢰서/동의서는 확장자와 Content-Type 이 PDF 이지만,
 *   실측 결과 내용은 "A4 300dpi 스캔 JPEG 1장"이다(1페이지 + /DCTDecode).
 *   그래서 PDF 를 렌더링하지 않고 내부 JPEG 스트림을 그대로 꺼내면
 *   무손실이고 CPU 를 거의 쓰지 않으며, 프론트는 일반 이미지 뷰어를 그대로 쓸 수 있다.
 *
 * 처리 순서
 *   [1] 페이지 리소스에서 이미지 XObject 를 찾아 원본 인코딩 스트림을 그대로 반환 (무손실, 기본 경로)
 *   [2] 원본 스트림을 못 얻으면 디코딩된 BufferedImage 를 JPEG 으로 재인코딩
 *   [3] 이미지 XObject 자체가 없으면(텍스트·벡터 PDF) 첫 페이지를 렌더링
 *   [4] 그래도 실패하면 예외 → 호출측은 원본 PDF 다운로드로 폴백한다
 *
 * PDFBox 는 블로킹 API 이므로 반드시 [Dispatchers.IO] 에서 실행한다.
 */
@Component
class PdfImageExtractor {

    companion object {
        /** [3] 폴백 렌더링 해상도. 스캔본 원본이 300dpi 이므로 같은 값을 쓴다. */
        private const val FALLBACK_RENDER_DPI = 300f

        /** 원본 스트림을 그대로 쓸 수 있는 필터. 이 필터면 디코딩 없이 바로 브라우저가 렌더링한다. */
        private val PASSTHROUGH_FILTERS: Map<COSName, String> = mapOf(
            COSName.DCT_DECODE to "image/jpeg",
            COSName.JPX_DECODE to "image/jp2"
        )
    }

    /**
     * @param pdfBytes PDF 원본 바이트
     * @param logKey 로그 식별용 키(S3 objectKey 등)
     */
    suspend fun extractFirstPageImage(pdfBytes: ByteArray, logKey: String): ExtractedImage =
        withContext(Dispatchers.IO) {
            try {
                Loader.loadPDF(pdfBytes).use { document ->
                    if (document.numberOfPages < 1) {
                        throw DocumentImageExtractException("페이지가 없는 PDF 입니다. ($logKey)")
                    }

                    val page = document.getPage(0)

                    // [1][2] 페이지 리소스의 이미지 XObject 탐색
                    findImage(page.resources, depth = 0)?.let { return@withContext it }

                    // [3] 이미지가 없으면 렌더링 폴백
                    logger.info { "[DOC-IMG] 이미지 XObject 없음 - 렌더링 폴백 key=$logKey" }
                    renderFirstPage(document)
                }
            } catch (ex: DocumentImageExtractException) {
                throw ex
            } catch (ex: Exception) {
                logger.error(ex) { "[DOC-IMG] 이미지 추출 실패 key=$logKey" }
                throw DocumentImageExtractException("문서 이미지를 만들지 못했습니다. ($logKey)", ex)
            }
        }

    /**
     * 리소스 트리에서 첫 이미지 XObject 를 찾는다.
     *
     * Form XObject 안에 이미지가 중첩된 PDF 도 있어 제한된 깊이까지 재귀한다.
     * 무한 재귀(순환 참조)를 막기 위해 깊이를 2로 제한한다.
     */
    private fun findImage(resources: PDResources?, depth: Int): ExtractedImage? {
        if (resources == null || depth > 2) return null

        for (name in resources.xObjectNames) {
            val xObject = try {
                resources.getXObject(name)
            } catch (ex: Exception) {
                // 개별 XObject 파싱 실패가 전체 실패로 번지지 않게 한다.
                logger.debug(ex) { "[DOC-IMG] XObject 파싱 실패 name=$name" }
                continue
            }

            when (xObject) {
                is PDImageXObject -> toExtractedImage(xObject)?.let { return it }
                is PDFormXObject -> findImage(xObject.resources, depth + 1)?.let { return it }
                else -> Unit
            }
        }

        return null
    }

    /**
     * 이미지 XObject 를 바이트로 변환한다.
     *
     * 분기
     *   [1] DCTDecode / JPXDecode : 원본 스트림을 그대로 반환 (재인코딩 없음)
     *   [2] 그 외(FlateDecode, CCITTFax 등) : 디코딩 후 JPEG 재인코딩
     */
    private fun toExtractedImage(image: PDImageXObject): ExtractedImage? {
        val filters = image.stream.filters ?: emptyList()
        val passthrough = PASSTHROUGH_FILTERS.entries.firstOrNull { filters.contains(it.key) }

        if (passthrough != null) {
            return try {
                // createInputStream 은 COSName 이 아니라 필터명 문자열 목록을 받는다.
                // stopFilter 를 주면 그 필터를 "적용하지 않은" 상태의 스트림이 나온다.
                // 즉 DCTDecode 를 stop 으로 주면 디코딩 전 원본 JPEG 바이트가 그대로 나온다.
                val stopFilters = listOf(passthrough.key.name)
                val raw = image.stream.createInputStream(stopFilters).use { it.readBytes() }
                if (raw.isEmpty()) null else ExtractedImage(raw, passthrough.value)
            } catch (ex: Exception) {
                logger.debug(ex) { "[DOC-IMG] 원본 스트림 추출 실패 - 재인코딩으로 전환" }
                encodeAsJpeg(runCatching { image.image }.getOrNull())
            }
        }

        return encodeAsJpeg(runCatching { image.image }.getOrNull())
    }

    /** 첫 페이지를 이미지로 렌더링한다. 텍스트·벡터 PDF 용 폴백. */
    private fun renderFirstPage(document: PDDocument): ExtractedImage {
        val rendered = PDFRenderer(document).renderImageWithDPI(0, FALLBACK_RENDER_DPI)
        return encodeAsJpeg(rendered)
            ?: throw DocumentImageExtractException("렌더링 결과를 JPEG 으로 변환하지 못했습니다.")
    }

    /**
     * BufferedImage 를 JPEG 으로 인코딩한다.
     *
     * JPEG 은 알파 채널을 지원하지 않으므로 TYPE_INT_RGB 로 옮겨 담는다.
     * 이 과정을 빼면 ImageIO 가 조용히 실패하거나 색이 깨진 이미지를 만든다.
     */
    private fun encodeAsJpeg(source: BufferedImage?): ExtractedImage? {
        if (source == null) return null

        val rgb = if (source.type == BufferedImage.TYPE_INT_RGB) {
            source
        } else {
            BufferedImage(source.width, source.height, BufferedImage.TYPE_INT_RGB).also { target ->
                val graphics = target.createGraphics()
                try {
                    graphics.drawImage(source, 0, 0, java.awt.Color.WHITE, null)
                } finally {
                    graphics.dispose()
                }
            }
        }

        val output = ByteArrayOutputStream()
        val written = ImageIO.write(rgb, "jpg", output)
        return if (written && output.size() > 0) {
            ExtractedImage(output.toByteArray(), "image/jpeg")
        } else {
            null
        }
    }
}
