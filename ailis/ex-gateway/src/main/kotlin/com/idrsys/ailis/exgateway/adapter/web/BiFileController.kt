package com.idrsys.ailis.exgateway.adapter.web

import com.idrsys.ailis.exgateway.application.dto.inner.BiFileLinkSaveCommand
import com.idrsys.ailis.exgateway.application.required.external.ReqServicePort
import com.idrsys.ailis.exgateway.infrastructure.config.SftpProperties
import com.idrsys.ailis.exgateway.infrastructure.security.ApiKeyAuthenticationFilter
import com.idrsys.ailis.exgateway.infrastructure.sftp.SftpService
import com.idrsys.ailis.exgateway.shared.util.TstReqDtNoParser
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestAttribute
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/samples")
@Tag(name = "BiFileController", description = "BI 파일 등록 API")
class BiFileController(
    private val reqServicePort: ReqServicePort,
    private val sftpService: SftpService,
    private val sftpProperties: SftpProperties,
    @Value("\${app.file-download.domain:http://localhost:61230}") private val downloadDomain: String,
) {

    @Operation(summary = "BI 파일 등록 (SFTP 업로드 후 호출)")
    @PostMapping("/{id}/services/{code}/files/{file:.+}")
    suspend fun register(
        @PathVariable id: String,
        @PathVariable code: String,
        @PathVariable file: String,
        @RequestAttribute(ApiKeyAuthenticationFilter.CLIENT_INFO_ATTRIBUTE)
        clientInfo: ApiKeyAuthenticationFilter.ClientInfo
    ): ResponseEntity<Any> {
        val (tstReqDt, tstReqNo) = TstReqDtNoParser.parse(id)

        val prefix = id.substring(0, 8)
        val remotePath = "${sftpProperties.basePath}/$prefix/${id}${code}/$file"

        val fileSize = sftpService.stat(remotePath)
            ?: return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(mapOf("message" to "해당 경로에 파일이 존재하지 않습니다."))

        val dotIdx = file.lastIndexOf('.')
        val fileNm = if (dotIdx >= 0) file.substring(0, dotIdx) else file
        val fileExt = if (dotIdx >= 0) file.substring(dotIdx + 1) else null

        reqServicePort.saveTstLinkRst(
            BiFileLinkSaveCommand(
                tstReqDt = tstReqDt,
                tstReqNo = tstReqNo,
                tstCd = code,
                url = "$downloadDomain/samples/$id/services/$code/files/$file",
                fileNm = fileNm,
                fileExt = fileExt,
                fileSize = fileSize,
                creator = clientInfo.organizationSerial
            )
        )

        return ResponseEntity.ok().build<Any>()
    }
}
