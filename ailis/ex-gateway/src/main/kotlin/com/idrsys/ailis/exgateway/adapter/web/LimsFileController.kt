package com.idrsys.ailis.exgateway.adapter.web

import com.idrsys.ailis.exgateway.application.usecase.LimsReportUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ContentDisposition
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.nio.charset.StandardCharsets

@RestController
@RequestMapping("/api/lims/files")
@Tag(name = "LimsFileController", description = "LIMS 파일 다운로드 API")
class LimsFileController(
    private val limsReportUseCase: LimsReportUseCase
) {

    @Operation(summary = "첨부파일 다운로드")
    @GetMapping("/{attachedFileId}/download")
    suspend fun downloadFile(
        @PathVariable attachedFileId: String
    ): ResponseEntity<ByteArray> {
        val (orgFileName, bytes) = limsReportUseCase.downloadFile(attachedFileId)
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .header(
                HttpHeaders.CONTENT_DISPOSITION,
                ContentDisposition.attachment()
                    .filename(orgFileName, StandardCharsets.UTF_8)
                    .build()
                    .toString()
            )
            .body(bytes)
    }
}
