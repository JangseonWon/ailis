package com.gcgenome.alis.service

import com.gcgenome.alis.errors.*
import com.gcgenome.alis.models.*
import com.gcgenome.alis.models.OperationWithoutPageEnum.SEND_RESULT_ARIS
import kotlinx.coroutines.reactive.awaitSingle
import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.rendering.ImageType
import org.apache.pdfbox.rendering.PDFRenderer
import org.springframework.beans.factory.annotation.Value
import org.springframework.core.io.ByteArrayResource
import org.springframework.http.MediaType
import org.springframework.http.client.MultipartBodyBuilder
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBodilessEntity
import reactor.core.publisher.Mono
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.time.format.DateTimeFormatter
import java.util.*
import javax.imageio.ImageIO

@Service
class ProcedureAris(
    @Value("\${aris.api.url}")
    private val arisUrl: String,
    @Value("\${aris.api.key}")
    private val arisApiKey: String
) {
    val webClient: WebClient = WebClient.builder()
        .baseUrl(arisUrl)
        .build()

    suspend fun checkArisState(bundle: RequestBundle) {
        val request = bundle.publishRequest.requestDate
            .format(DateTimeFormatter.ofPattern("yyyyMMdd")) +
                bundle.publishRequest.requestNo

        val response = webClient.get()
            .uri("https://aris-ex.gcgenome.com/api/lims/items/$request/${bundle.publishRequest.service}/status")
            .header("Authorization", arisApiKey)
            .retrieve()
            .onStatus({ status -> !status.is2xxSuccessful }) { res ->
                res.bodyToMono(String::class.java)
                    .defaultIfEmpty("")
                    .map { body ->
                        StateChangeException("ARIS 상태가 비정상적입니다. status=${res.statusCode().value()}, body=$body")
                    }
            }
            .bodyToMono(ArisStateResponse::class.java)
            .awaitSingle()

        if(response.tstReqStatCd == "RQST_F") throw StateChangeException("ARIS 상태가 이미 최종상태입니다.")
    }


    suspend fun resultAris(alisRequest: AlisRequest, transId: String) {
        val request = alisRequest.bundle.publishRequest.requestDate
            .format(DateTimeFormatter.ofPattern("yyyyMMdd")) +
                alisRequest.bundle.publishRequest.requestNo
        val result = alisRequest.bundle.requests.first { it.operation == SEND_RESULT_ARIS }
        val subResults = result.results?.map(this::mapResult) ?: listOf()
        val requestBody = ArisResultRequest(
            rstShort = result.textShort?:throw TextException("ARIS 전송 : 서술형 결과가 입력되지 않았습니다."),
            rstTxt = result.text?:throw TextException("ARIS 전송 : 서술형 결과가 입력되지 않았습니다."),
            subResults = subResults
        )

        webClient.post()
            .uri("https://aris-ex.gcgenome.com/api/lims/reports/$request/${alisRequest.bundle.publishRequest.service}/result-text")
            .header("Authorization", arisApiKey)
            .header("Content-Type", "application/json")
            .bodyValue(requestBody)
            .retrieve()
            .onStatus({ status -> !status.is2xxSuccessful }) { res ->
                res.bodyToMono(Map::class.java)
                    .defaultIfEmpty(emptyMap<String, Any>())
                    .map { body ->
                        val error = body["error"] as? String ?: "unknown error"
                        PdfException("ARIS 에러: $error")
                    }
            }
            .awaitBodilessEntity()
        // 해당 api는 empty body를 전송함
    }

    suspend fun sendPdfAris(alisRequest: AlisRequest, transId: String) {
        val request = alisRequest.bundle.publishRequest.requestDate
            .format(DateTimeFormatter.ofPattern("yyyyMMdd")) +
                alisRequest.bundle.publishRequest.requestNo
        val builder = MultipartBodyBuilder()
        builder.part("file", object: ByteArrayResource(alisRequest.data?:throw PdfException("PDF 데이터가 없습니다")) {
            override fun getFilename(): String = "${request}_${alisRequest.bundle.publishRequest.service}.pdf"
        }).contentType(MediaType.APPLICATION_PDF)
        builder.part("transmissionId", transId)

        webClient.post()
            .uri("https://aris-ex.gcgenome.com/api/lims/reports/$request/${alisRequest.bundle.publishRequest.service}/pdf")
            .header("Authorization", arisApiKey)
            .contentType(MediaType.MULTIPART_FORM_DATA)
            .bodyValue(builder.build())
            .retrieve()
            .onStatus({ status -> !status.is2xxSuccessful }) { res ->
                res.bodyToMono(Map::class.java)
                    .map { body ->
                        val error = body["error"] as? String ?: "unknown error"
                        PdfException("ARIS 에러: $error")
                    }
            }
            .awaitBodilessEntity()
        // 해당 api는 empty body를 전송함
    }

    suspend fun createImgTotalAris(alisRequest: AlisRequest, transId: String) {
        val request = alisRequest.bundle.publishRequest.requestDate
            .format(DateTimeFormatter.ofPattern("yyyyMMdd")) +
                alisRequest.bundle.publishRequest.requestNo
        val doc = PDDocument.load(alisRequest.data)
        val renderer = PDFRenderer(doc)
        var height = 0
        var width = 0
        val cache = LinkedList<BufferedImage>()
        for (page in 0 until doc.numberOfPages) {
            val image = renderer.renderImageWithDPI(page, 93f, ImageType.RGB)
            cache.add(image)
            width = image.width.coerceAtLeast(width)
            height += image.height
        }
        doc.close()
        val image = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
        val g = image.graphics
        var cursor = 0
        for (image2 in cache) {
            g.drawImage(image2, 0, cursor, null)
            cursor += image2.height
        }
        alisRequest.data = bufferedImageToBytes(image)
        val builder = MultipartBodyBuilder()
        builder.part("file",  object : ByteArrayResource(alisRequest.data!!) {
            override fun getFilename(): String = "${request}_${alisRequest.bundle.publishRequest.service}.jpg"
        }).contentType(MediaType.IMAGE_JPEG)
        builder.part("transmissionId", transId)

        webClient.post()
            .uri("https://aris-ex.gcgenome.com/api/lims/reports/$request/${alisRequest.bundle.publishRequest.service}/merged-image")
            .header("Authorization", arisApiKey)
            .contentType(MediaType.MULTIPART_FORM_DATA)
            .bodyValue(builder.build())
            .retrieve()
            .onStatus({ status -> !status.is2xxSuccessful }) { res ->
                res.bodyToMono(Map::class.java)
                    .map { body ->
                        val error = body["error"] as? String ?: "unknown error"
                        PdfException("ARIS 에러: $error")
                    }
            }
            .awaitBodilessEntity()
        // 해당 api는 empty body를 전송함
    }

    suspend fun createImgDivAris(alisRequest: AlisRequest, transId: String) {
        val doc = PDDocument.load(alisRequest.data)
        val renderer = PDFRenderer(doc)
        val request = alisRequest.bundle.publishRequest.requestDate
            .format(DateTimeFormatter.ofPattern("yyyyMMdd")) +
                alisRequest.bundle.publishRequest.requestNo

        for (page in 0 until doc.numberOfPages) {
            val image = renderer.renderImageWithDPI(page, 93f, ImageType.RGB)
            val data = bufferedImageToBytes(image)

            val success = sendPdfPageToAris(
                request = request,
                service = alisRequest.bundle.publishRequest.service,
                transId = transId,
                data = data,
                filename = "${request}_${page + 1}.jpg",
                currentPage = page+1,
                maxPage = doc.numberOfPages
            )

            if (!success) {
                throw ImgDivException("imgDiv ${page + 1} 번째 페이지 전송 실패")
            }
        }
        doc.close()
    }

    suspend fun changeArisStatus(bundle: RequestBundle) {
        val request = bundle.publishRequest.requestDate
            .format(DateTimeFormatter.ofPattern("yyyyMMdd")) +
                bundle.publishRequest.requestNo
        webClient.patch()
            .uri("https://aris-ex.gcgenome.com/api/lims/items/$request/${bundle.publishRequest.service}/status")
            .header("Authorization", arisApiKey)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(mapOf("statusCd" to "RQST_F"))
            .retrieve()
            .onStatus({ httpStatus -> !httpStatus.is2xxSuccessful }) { res ->
                res.bodyToMono(String::class.java)
                    .defaultIfEmpty("")
                    .map { responseBody ->
                        StateChangeException("ARIS 상태 변경 실패. status=${res.statusCode().value()}, body=$responseBody")
                    }
            }
            .toBodilessEntity()
            .map { response -> response.statusCode.is2xxSuccessful }
            .awaitSingle()
    }

    private suspend fun sendPdfPageToAris(
        request: String,
        service: String,
        transId: String,
        data: ByteArray,
        filename: String,
        maxRetries: Int = 3,
        currentPage: Int,
        maxPage: Int
    ): Boolean {
        repeat(maxRetries) { attempt ->
            val builder = MultipartBodyBuilder()
            builder.part("file", object : ByteArrayResource(data) {
                override fun getFilename(): String = filename
            }).contentType(MediaType.IMAGE_JPEG)
            builder.part("transmissionId", transId)
            builder.part("pageNo", currentPage)
            builder.part("totalPageCount", maxPage)
            val success = webClient.post()
                .uri("https://aris-ex.gcgenome.com/api/lims/reports/$request/$service/page-images")
                .header("Authorization", arisApiKey)
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .bodyValue(builder.build())
                .exchangeToMono { res ->
                    if (res.statusCode().is2xxSuccessful) {
                        Mono.just(true)
                    } else {
                        res.bodyToMono(Map::class.java)
                            .defaultIfEmpty(emptyMap<String, Any>())
                            .map { body ->
                                val error = body["error"] as? String ?: "unknown error"
                                println("ARIS 전송 실패. attempt=${attempt + 1}, status=${res.statusCode().value()}, error=$error")
                                false
                            }
                    }
                }
                .onErrorReturn(false)
                .awaitSingle()

            if (success) {
                return true
            }
        }

        return false
    }

    private fun mapResult(subResult: AlisResult): SubResult {
        return SubResult(
            tstSubCd = subResult.subCode,
            tstRst = subResult.result1
        )
    }

    private fun bufferedImageToBytes(img: BufferedImage): ByteArray {
        val baos = ByteArrayOutputStream()
        ImageIO.write(img, "jpg", baos)
        baos.flush()
        baos.close()
        return baos.toByteArray()
    }
}
