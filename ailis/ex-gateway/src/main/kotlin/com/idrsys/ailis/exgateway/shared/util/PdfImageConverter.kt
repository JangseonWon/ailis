package com.idrsys.ailis.exgateway.shared.util

import org.apache.pdfbox.Loader
import org.apache.pdfbox.rendering.ImageType
import org.apache.pdfbox.rendering.PDFRenderer
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO

/**
 * PDF → 이미지 변환 유틸리티.
 * 기존 LIMS_image Procedure.kt의 createImgDiv / createImgTotal 로직 이식.
 */
object PdfImageConverter {

    private const val DEFAULT_DPI = 93f

    data class PdfConversionResult(
        val pageImages: List<ByteArray>,
        val mergedImage: ByteArray,
        val pageCount: Int
    )

    /**
     * PDF를 낱장이미지 + 통이미지로 한번에 변환.
     * PDDocument를 1번만 열어서 페이지별 렌더링 → 낱장 JPG + 통이미지 JPG 생성.
     */
    fun convert(pdfBytes: ByteArray, dpi: Float = DEFAULT_DPI): PdfConversionResult {
        val doc = Loader.loadPDF(pdfBytes)
        try {
            val renderer = PDFRenderer(doc)
            val pageCount = doc.numberOfPages
            val pageImages = mutableListOf<ByteArray>()

            // 1st pass: 페이지별 렌더링 → 낱장 JPG + 통이미지 크기 계산
            var totalHeight = 0
            var maxWidth = 0
            val pageDimensions = mutableListOf<Pair<Int, Int>>() // width, height per page

            for (page in 0 until pageCount) {
                val image = renderer.renderImageWithDPI(page, dpi, ImageType.RGB)
                pageImages.add(bufferedImageToJpgBytes(image))
                pageDimensions.add(image.width to image.height)
                maxWidth = image.width.coerceAtLeast(maxWidth)
                totalHeight += image.height
                image.flush() // 메모리 해제
            }

            // 2nd pass: 통이미지 생성 — 페이지별 재렌더링하며 캔버스에 직접 그리기 (메모리 절약)
            val merged = BufferedImage(maxWidth, totalHeight, BufferedImage.TYPE_INT_RGB)
            val g = merged.graphics
            var cursor = 0
            for (page in 0 until pageCount) {
                val image = renderer.renderImageWithDPI(page, dpi, ImageType.RGB)
                g.drawImage(image, 0, cursor, null)
                cursor += image.height
                image.flush()
            }
            g.dispose()
            val mergedBytes = bufferedImageToJpgBytes(merged)
            merged.flush()

            return PdfConversionResult(
                pageImages = pageImages,
                mergedImage = mergedBytes,
                pageCount = pageCount
            )
        } finally {
            doc.close()
        }
    }

    /**
     * PDF가 유효한지 (로드 가능 + 페이지 존재) 검증만 수행.
     * @return 페이지 수
     */
    fun validateAndGetPageCount(pdfBytes: ByteArray): Int {
        val doc = Loader.loadPDF(pdfBytes)
        try {
            return doc.numberOfPages
        } finally {
            doc.close()
        }
    }

    private fun bufferedImageToJpgBytes(img: BufferedImage): ByteArray {
        val baos = ByteArrayOutputStream()
        ImageIO.write(img, "jpg", baos)
        baos.flush()
        return baos.toByteArray()
    }
}
