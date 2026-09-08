package com.idrsys.ailis.fotst.adapter.web

import com.idrsys.ailis.fotst.application.dto.request.excelInfo.ExcelInfoDeleteCommand
import com.idrsys.ailis.fotst.application.dto.request.excelInfo.ExcelInfoSearchParam
import com.idrsys.ailis.fotst.application.dto.request.excelInfo.ExcelProcessUploadCommand
import com.idrsys.ailis.fotst.application.dto.response.ExcelInfoDeleteResponse
import com.idrsys.ailis.fotst.application.dto.response.ExcelInfoListResponse
import com.idrsys.ailis.fotst.application.dto.response.ExcelProcessUploadResponse
import com.idrsys.ailis.fotst.application.usecase.ExcelInfoUseCase
import com.idrsys.ailis.fotst.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.ContentDisposition
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.reactive.function.server.ServerResponse
import org.springframework.web.reactive.function.server.bodyValueAndAwait
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@RestController
@RequestMapping("/api/req/rbs/excel-info")
@Tag(name = "ExcelInfoController", description = "엑셀정보 Controller")
class ExcelInfoController(
    private val excelInfoUseCase: ExcelInfoUseCase
) {
    @GetMapping
    @Operation(summary = "getExcelInfoPage", description = "엑셀정보 관리 목록")
    suspend fun getExcelInfoList(
        @ParameterObject @Parameter(hidden = true) searchParam: ExcelInfoSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<ExcelInfoListResponse> {
        return excelInfoUseCase.getExcelInfoPage(searchParam, pageable)
    }

    @PostMapping("/process-upload")
    @Operation(summary = "processUpload", description = "엑셀 파일 업로드 및 파싱 처리")
    suspend fun processUpload(
        @RequestBody command: ExcelProcessUploadCommand,
        @RequestHeader("X-Frgn-Acct-Yn", defaultValue = "false") @Parameter(hidden = true) frgnAcctYn: Boolean,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): ExcelProcessUploadResponse {
        return excelInfoUseCase.processUpload(command, auth.userId, frgnAcctYn)
    }

    @PostMapping("/delete")
    @Operation(summary = "deleteExcelInfos", description = "엑셀 정보 및 파일 삭제")
    suspend fun deleteExcelInfos(
        @RequestBody command: ExcelInfoDeleteCommand
    ): ExcelInfoDeleteResponse {
        return excelInfoUseCase.deleteExcelInfos(command)
    }

    @GetMapping("/download/{excelInfoId}")
    @Operation(summary = "downloadExcelFile", description = "업로드된 엑셀 파일 다운로드")
    suspend fun downloadExcelFile(
        @PathVariable excelInfoId: String
    ): org.springframework.http.ResponseEntity<ByteArray> {
        val (fileBytes, fileName) = excelInfoUseCase.downloadExcelFile(excelInfoId)
        val encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replace("+", "%20")
        val headers = HttpHeaders().apply {
            contentDisposition = ContentDisposition.attachment()
                .filename(encodedFileName)
                .build()
            contentType = MediaType.APPLICATION_OCTET_STREAM
            contentLength = fileBytes.size.toLong()
        }
        return org.springframework.http.ResponseEntity.ok()
            .headers(headers)
            .body(fileBytes)
    }
}
