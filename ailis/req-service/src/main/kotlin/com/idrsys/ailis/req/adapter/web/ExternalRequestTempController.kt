package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.payload.SaveRequestByExternalRequestId
import com.idrsys.ailis.req.application.dto.request.linkInfo.ApiRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.linkInfo.ExternalRequestSearchParam
import com.idrsys.ailis.req.application.dto.response.ExternalRequestExcelResponse
import com.idrsys.ailis.req.application.dto.response.ExternalRequestResponse
import com.idrsys.ailis.req.application.dto.response.RequestResponse
import com.idrsys.ailis.req.application.usecase.ExternalRequestTempUseCase
import com.idrsys.ailis.req.shared.vo.AuthenticationAdmin
import com.idrsys.reactive.excel.ReactiveExcelWriter
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springdoc.core.annotations.ParameterObject
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@RestController
@RequestMapping("/api/rbs/api-requests")
@Tag(name = "ExternalRequestTempController", description = "연동 의뢰 임시 저장소 Controller")
class ExternalRequestTempController(
    private val externalRequestTempUseCase: ExternalRequestTempUseCase,
    private val excelWriter: ReactiveExcelWriter,
) {
    @GetMapping
    @Operation(summary = "getExternalRequestInfoPage", description = "연동 의뢰 관리 목록")
    suspend fun getExternalRequestInfoList(
        @ParameterObject @Parameter(hidden = true) searchParam: ExternalRequestSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<ExternalRequestResponse> {
        return externalRequestTempUseCase.getExternalRequestPage(searchParam, pageable)
    }

    @GetMapping("/{custCd}/{custTstCd}/{custTstReqNo}")
    @Operation(summary = "getExternalRequestDetail", description = "연동 의뢰 단건 조회")
    suspend fun getExternalRequestDetail(
        @PathVariable custCd: String,
        @PathVariable custTstCd: String,
        @PathVariable custTstReqNo: String,
    ): RequestResponse {
        return externalRequestTempUseCase.getExternalRequestDetail(custCd, custTstCd, custTstReqNo)
    }

    @PostMapping("/search")
    @Operation(summary = "getExternalRequestDetail", description = "연동 의뢰 검색")
    suspend fun getExternalRequestList(
        @RequestBody searchParam: ApiRequestSearchParam,
    ): List<RequestResponse> {
        return externalRequestTempUseCase.getExternalRequestDetailList(searchParam)
    }

    @GetMapping("/excel")
    @Operation(summary = "downloadApiRequestExcel", description = "연동 의뢰 목록 Excel 다운로드")
    suspend fun downloadExcel(
        @ParameterObject @Parameter(hidden = true) searchParam: ExternalRequestSearchParam,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): ResponseEntity<Flow<DataBuffer>> {
        val data = externalRequestTempUseCase.getExternalRequestExcelList(searchParam)
        val filename = "연동의뢰목록_${LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))}.xlsx"
        val encodedFilename = URLEncoder.encode(filename, StandardCharsets.UTF_8.toString())
        val excelFlow = excelWriter.generateExcel(data, ExternalRequestExcelResponse::class, "연동의뢰목록")
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''$encodedFilename")
            .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            .header("Access-Control-Expose-Headers", "Content-Disposition")
            .body(excelFlow)
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "saveRequestByExternalRequest", description = "임시 저장된 연동 의뢰를 실제 의뢰로 등록 (일괄 처리)")
    suspend fun saveRequestByExternalRequest(
        @RequestBody stgIds: SaveRequestByExternalRequestId,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): List<ExternalRequestResponse> {
        return externalRequestTempUseCase.saveRequestByExternalRequest(stgIds, auth.adminId)
    }
}
