package com.idrsys.ailis.exgateway.adapter.web

import com.idrsys.ailis.exgateway.application.usecase.ImedDocumentUseCase
import com.idrsys.ailis.exgateway.infrastructure.security.ApiKeyAuthenticationFilter.Companion.CLIENT_INFO_ATTRIBUTE
import com.idrsys.ailis.exgateway.infrastructure.security.ApiKeyAuthenticationFilter.ClientInfo
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.core.io.buffer.DataBufferUtils
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.codec.multipart.FilePart
import org.springframework.http.codec.multipart.Part
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestPart
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ServerWebExchange

@RestController
@RequestMapping("/api/imed")
@Tag(name = "ImedDocumentController", description = "i-MED 문서 업로드 API (동의서/의뢰서/기타)")
class ImedDocumentController(
    private val imedDocumentUseCase: ImedDocumentUseCase
) {

    private suspend fun Part.readAsString(): String =
        DataBufferUtils.join(content())
            .map { buffer ->
                val bytes = ByteArray(buffer.readableByteCount())
                buffer.read(bytes)
                DataBufferUtils.release(buffer)
                String(bytes, Charsets.UTF_8)
            }
            .awaitSingle()

    private fun ServerWebExchange.clientInfo(): ClientInfo =
        attributes[CLIENT_INFO_ATTRIBUTE] as ClientInfo

    @Operation(summary = "동의서 업로드", description = "fileTypeCd=IMED_AGR")
    @PostMapping("/agreements", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    @ResponseStatus(HttpStatus.NO_CONTENT)
    suspend fun uploadAgreement(
        @RequestPart("file") filePart: FilePart,
        @RequestPart("transmissionId") transmissionId: Part,
        @RequestPart("reqNo") reqNo: Part,
        exchange: ServerWebExchange
    ) {
        imedDocumentUseCase.uploadDocument(
            filePart = filePart,
            fileTypeCd = "IMED_AGR",
            tstReqDtNo = reqNo.readAsString(),
            transmissionId = transmissionId.readAsString(),
            creator = exchange.clientInfo().organizationSerial
        )
    }

    @Operation(summary = "의뢰서 업로드", description = "fileTypeCd=IMED_REQ")
    @PostMapping("/referrals", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    @ResponseStatus(HttpStatus.NO_CONTENT)
    suspend fun uploadReferral(
        @RequestPart("file") filePart: FilePart,
        @RequestPart("transmissionId") transmissionId: Part,
        @RequestPart("reqNo") reqNo: Part,
        exchange: ServerWebExchange
    ) {
        imedDocumentUseCase.uploadDocument(
            filePart = filePart,
            fileTypeCd = "IMED_REQ",
            tstReqDtNo = reqNo.readAsString(),
            transmissionId = transmissionId.readAsString(),
            creator = exchange.clientInfo().organizationSerial
        )
    }

    @Operation(summary = "기타 문서 업로드", description = "fileTypeCd=IMED_ETC")
    @PostMapping("/etc-documents", consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    @ResponseStatus(HttpStatus.NO_CONTENT)
    suspend fun uploadEtcDocument(
        @RequestPart("file") filePart: FilePart,
        @RequestPart("transmissionId") transmissionId: Part,
        @RequestPart("reqNo") reqNo: Part,
        exchange: ServerWebExchange
    ) {
        imedDocumentUseCase.uploadDocument(
            filePart = filePart,
            fileTypeCd = "IMED_ETC",
            tstReqDtNo = reqNo.readAsString(),
            transmissionId = transmissionId.readAsString(),
            creator = exchange.clientInfo().organizationSerial
        )
    }
}
