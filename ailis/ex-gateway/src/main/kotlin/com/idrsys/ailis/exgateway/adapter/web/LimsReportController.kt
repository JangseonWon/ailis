package com.idrsys.ailis.exgateway.adapter.web

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.idrsys.ailis.exgateway.application.dto.request.LimsResultTextCommand
import com.idrsys.ailis.exgateway.application.dto.response.LimsReportResponse
import com.idrsys.ailis.exgateway.application.usecase.LimsReportUseCase
import com.idrsys.ailis.exgateway.shared.util.extractLimsUpdater
import io.github.oshai.kotlinlogging.KotlinLogging
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.core.io.buffer.DataBufferUtils
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.codec.multipart.FilePart
import org.springframework.http.codec.multipart.Part
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import com.idrsys.ailis.exgateway.shared.exception.LimsNoRegisteredResultsException
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.server.ServerWebExchange

private val logger = KotlinLogging.logger {}

private suspend fun Part.readAsString(): String =
    DataBufferUtils.join(content())
        .map { buffer ->
            val bytes = ByteArray(buffer.readableByteCount())
            buffer.read(bytes)
            DataBufferUtils.release(buffer)
            String(bytes, Charsets.UTF_8)
        }
        .awaitSingle()


@RestController
@RequestMapping("/api/lims/reports")
@Tag(name = "LimsReportController", description = "LIMS 검사결과 보고서 API")
class LimsReportController(
    private val limsReportUseCase: LimsReportUseCase,
    private val objectMapper: ObjectMapper
) {

    @Operation(summary = "PDF 업로드")
    @PostMapping(
        "/{tstReqDtNo}/{tstCd}/pdf",
        consumes = [MediaType.MULTIPART_FORM_DATA_VALUE]
    )
    @ResponseStatus(HttpStatus.OK)
    suspend fun uploadPdf(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String,
        @RequestPart("file") filePart: FilePart,
        @RequestPart("transmissionId") transmissionId: Part,
        exchange: ServerWebExchange
    ) {
        logger.info { "uploadPdf contentType=${exchange.request.headers.contentType}" }
        val txId = transmissionId.readAsString()
        val updater = exchange.extractLimsUpdater()
        limsReportUseCase.uploadFile(tstReqDtNo, tstCd, filePart, "LIMS_PDF", null, null, txId, updater)
    }

    @Operation(summary = "페이지별 이미지 업로드")
    @PostMapping(
        "/{tstReqDtNo}/{tstCd}/page-images",
        consumes = [MediaType.MULTIPART_FORM_DATA_VALUE]
    )
    @ResponseStatus(HttpStatus.OK)
    suspend fun uploadPageImage(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String,
        @RequestPart("file") filePart: FilePart,
        @RequestPart("pageNo") pageNo: Part,
        @RequestPart("totalPageCount") totalPageCount: Part,
        @RequestPart("transmissionId") transmissionId: Part,
        exchange: ServerWebExchange
    ) {
        val page = pageNo.readAsString().toIntOrNull()
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pageNo")
        val total = totalPageCount.readAsString().toIntOrNull()
            ?: throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid totalPageCount")
        if (page < 1 || page > total)
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "pageNo($page) must be between 1 and totalPageCount($total)")
        val txId = transmissionId.readAsString()
        val updater = exchange.extractLimsUpdater()
        limsReportUseCase.uploadFile(tstReqDtNo, tstCd, filePart, "LIMS_PAGE_IMAGE", page, total, txId, updater)
    }

    @Operation(summary = "통이미지 업로드")
    @PostMapping(
        "/{tstReqDtNo}/{tstCd}/merged-image",
        consumes = [MediaType.MULTIPART_FORM_DATA_VALUE]
    )
    @ResponseStatus(HttpStatus.OK)
    suspend fun uploadMergedImage(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String,
        @RequestPart("file") filePart: FilePart,
        @RequestPart("transmissionId") transmissionId: Part,
        exchange: ServerWebExchange
    ) {
        logger.info { "uploadMergedImage contentType=${exchange.request.headers.contentType}" }
        val txId = transmissionId.readAsString()
        val updater = exchange.extractLimsUpdater()
        limsReportUseCase.uploadFile(tstReqDtNo, tstCd, filePart, "LIMS_MERGED_IMAGE", null, null, txId, updater)
    }

    @Operation(summary = "결과 텍스트 저장")
    @PostMapping(
        "/{tstReqDtNo}/{tstCd}/result-text",
        consumes = [MediaType.APPLICATION_JSON_VALUE]
    )
    @ResponseStatus(HttpStatus.OK)
    suspend fun saveResultText(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String,
        @RequestBody command: LimsResultTextCommand,
        exchange: ServerWebExchange
    ) {
        command.rstShort?.let {
            if (it.length >= 4000)
                throw ResponseStatusException(HttpStatus.BAD_REQUEST, "rstShort must be less than 4000 characters")
        }
        val updater = exchange.extractLimsUpdater()
        limsReportUseCase.saveResultText(tstReqDtNo, tstCd, command, updater)
    }
/*
    @Operation(summary = "재전송을 위한 보고서 초기화 (파일 삭제 + report 삭제)")
    @DeleteMapping("/{tstReqDtNo}/{tstCd}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    suspend fun resetReport(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String,
        exchange: ServerWebExchange
    ) {
        val updater = exchange.extractLimsUpdater()
        limsReportUseCase.resetReport(tstReqDtNo, tstCd, updater)
    }
*/
    @Operation(summary = "결과 조회")
    @GetMapping("/{tstReqDtNo}/{tstCd}")
    suspend fun getReport(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String
    ): LimsReportResponse {
        return limsReportUseCase.getReport(tstReqDtNo, tstCd)
            ?: throw LimsNoRegisteredResultsException(tstReqDtNo, tstCd)
    }

    @Operation(summary = "labs 결과 재전송 (GCLabs Genome API 재호출)")
    @PostMapping("/{tstReqDtNo}/{tstCd}/resend")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    suspend fun resendGenomeApis(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String
    ) {
        limsReportUseCase.resendGenomeApis(tstReqDtNo, tstCd, "LIMS")
    }

    @Operation(summary = "PDF + 결과텍스트 통합 발행 (PDF → 이미지 변환 + 파일 업로드 + report 저장)")
    @PostMapping(
        "/{tstReqDtNo}/{tstCd}/publish",
        consumes = [MediaType.MULTIPART_FORM_DATA_VALUE]
    )
    @ResponseStatus(HttpStatus.OK)
    suspend fun publishReport(
        @PathVariable tstReqDtNo: String,
        @PathVariable tstCd: String,
        @RequestPart("file") filePart: FilePart,
        @RequestPart("command") commandPart: Part,
        exchange: ServerWebExchange
    ) {
        // PDF 바이트 추출
        val pdfBytes = DataBufferUtils.join(filePart.content())
            .map { buffer ->
                val bytes = ByteArray(buffer.readableByteCount())
                buffer.read(bytes)
                DataBufferUtils.release(buffer)
                bytes
            }
            .awaitSingle()

        if (pdfBytes.isEmpty()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "PDF file is empty")
        }

        // command JSON 파싱
        val commandJson = commandPart.readAsString()
        val command = objectMapper.readValue<LimsResultTextCommand>(commandJson)

        command.rstShort?.let {
            if (it.length >= 4000)
                throw ResponseStatusException(HttpStatus.BAD_REQUEST, "rstShort must be less than 4000 characters")
        }

        val updater = exchange.extractLimsUpdater()
        limsReportUseCase.publishReport(tstReqDtNo, tstCd, pdfBytes, command, updater)
    }

}
