package com.idrsys.ailis.exgateway.adapter.web

import com.idrsys.ailis.exgateway.application.dto.inner.ExternalRequestSearchParam
import com.idrsys.ailis.exgateway.application.dto.response.PartnerServiceResponse
import com.idrsys.ailis.exgateway.application.dto.response.RequestResponseBySeverance
import com.idrsys.ailis.exgateway.application.dto.response.RequestSearchResponseBySeverance
import com.idrsys.ailis.exgateway.application.usecase.PartnerRequestUseCase
import com.idrsys.ailis.exgateway.infrastructure.security.ApiKeyAuthenticationFilter
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import java.time.LocalDate
import org.springframework.http.ContentDisposition
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import org.springframework.web.server.ResponseStatusException
import java.nio.charset.StandardCharsets

// labs 이외 api 컨트롤러
// 건협,
// GCCL,신촌세브란스

@RestController
@Tag(name = "RequestController", description = "의뢰 CRUD API")
class PartnerRequestController(
    private val partnerRequestUseCase: PartnerRequestUseCase
) {
    /*
     * Partner request registration version differences.
     *
     * v1 (application/vnd.request.v1+json, 건협)
     * - 검사 매핑 키는 request body의 `service` 값이다.
     * - URL의 `{request-serial}`은 검사 매핑 조회에 사용하지 않는다.
     * - 현재 service layer에서 저장 시 `custTstCd` 값으로 기록한다.
     *
     * v2 (application/vnd.request.v2+json, GCCL/신촌세브란스)
     * - 검사 매핑 키는 URL의 `{request-serial}` 값이다.
     * - 이 값은 `scs_cust_tst_cd_mpg.cust_tst_cd`와 매칭되어 내부 `tst_cd`를 찾는다.
     * - request body의 `service` 값은 사용하지 않는다.
     */
    @PutMapping(
        "/api/samples/{sample-serial}/requests/{request-serial}",
        consumes = [REQUEST_MEDIA_TYPE_V1_JSON, REQUEST_MEDIA_TYPE_V2_JSON],
        produces = [REQUEST_MEDIA_TYPE_V1_JSON, REQUEST_MEDIA_TYPE_V2_JSON]
    )
    @Operation(summary = "의뢰 등록", description = "의뢰 정보를 등록합니다.")
    suspend fun createRequest(
        @RequestAttribute(ApiKeyAuthenticationFilter.CLIENT_INFO_ATTRIBUTE) clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        @RequestHeader(HttpHeaders.CONTENT_TYPE, required = false) contentTypeHeader: String?,
        @PathVariable(name = "sample-serial") sampleSerial: String,
        @PathVariable(name = "request-serial") requestSerial: String,
        @RequestBody rawBody: String
    ): ResponseEntity<RequestResponseBySeverance> {
        if (contentTypeHeader == null || (!contentTypeHeader.contains(REQUEST_MEDIA_TYPE_V1_JSON) && !contentTypeHeader.contains(REQUEST_MEDIA_TYPE_V2_JSON))) {
            throw ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "Content-Type header must be $REQUEST_MEDIA_TYPE_V1_JSON or $REQUEST_MEDIA_TYPE_V2_JSON")
        }
        val result = partnerRequestUseCase.createRequest(contentTypeHeader, clientInfo, sampleSerial, requestSerial, rawBody)
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_JSON)
            .body(result)
    }

    @GetMapping(
        "/api/requests",
        produces = [REQUEST_MEDIA_TYPE_V1, MediaType.APPLICATION_JSON_VALUE]
    )
    @Operation(summary = "의뢰 검색", description = "의뢰 정보를 검색 조건으로 조회합니다.")
    suspend fun searchRequests(
        @RequestAttribute(ApiKeyAuthenticationFilter.CLIENT_INFO_ATTRIBUTE) clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        @RequestHeader(HttpHeaders.CONTENT_TYPE, required = false) contentTypeHeader: String?,
        @RequestParam("request-date-from", required = false) requestDateFrom: LocalDate?,
        @RequestParam("request-date-to", required = false) requestDateTo: LocalDate?,
        @RequestParam("report-date-from", required = false) reportDateFrom: LocalDate?,
        @RequestParam("report-date-to", required = false) reportDateTo: LocalDate?,
        @RequestParam("request-serial", required = false) requestSerial: String?,
        @RequestParam("sample-serial", required = false) sampleSerial: String?,
        @RequestParam(required = false) reported: Boolean?,
    ): ResponseEntity<List<RequestSearchResponseBySeverance?>> {
        if (contentTypeHeader == null || !contentTypeHeader.contains(REQUEST_MEDIA_TYPE_V1)) {
            throw ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "Content-Type header must be $REQUEST_MEDIA_TYPE_V1")
        }
        val param = ExternalRequestSearchParam(requestDateFrom, requestDateTo, reportDateFrom, reportDateTo, requestSerial, sampleSerial, reported)
        val result = partnerRequestUseCase.searchRequests(clientInfo.organizationSerial, param)
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_JSON)
            .body(result)
    }

    @DeleteMapping(
        "/api/samples/{sample-serial}/requests/{request-serial}"
    )
    @Operation(summary = "의뢰 취소", description = "의뢰 정보를 취소합니다.")
    suspend fun deleteRequest(
        @RequestAttribute(ApiKeyAuthenticationFilter.CLIENT_INFO_ATTRIBUTE) clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        @RequestHeader(HttpHeaders.CONTENT_TYPE, required = false) contentTypeHeader: String?,
        @PathVariable(name = "sample-serial") sampleSerial: String,
        @PathVariable(name = "request-serial") requestSerial: String,
    ): ResponseEntity<Void> {
        if (contentTypeHeader == null || !contentTypeHeader.contains(REQUEST_MEDIA_TYPE_V1)) {
            throw ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "Content-Type header must be $REQUEST_MEDIA_TYPE_V1")
        }
        partnerRequestUseCase.deleteRequest(clientInfo.organizationSerial, sampleSerial, requestSerial)
        return ResponseEntity.ok().build()
    }

    @GetMapping(
        "/api/services",
        produces = [REQUEST_MEDIA_TYPE_V1, MediaType.APPLICATION_JSON_VALUE]
    )
    @Operation(summary = "검사 검색", description = "계약된 검사 정보를 조회합니다.")
    suspend fun searchServices(
        @RequestAttribute(ApiKeyAuthenticationFilter.CLIENT_INFO_ATTRIBUTE) clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        @RequestHeader(HttpHeaders.CONTENT_TYPE, required = false) contentTypeHeader: String?,
    ): ResponseEntity<List<PartnerServiceResponse>> {
        if (contentTypeHeader == null || !contentTypeHeader.contains(REQUEST_MEDIA_TYPE_V1)) {
            throw ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "Content-Type header must be $REQUEST_MEDIA_TYPE_V1")
        }
        val result = partnerRequestUseCase.searchServices(clientInfo.organizationSerial)
        return ResponseEntity.ok()
            .contentType(MediaType.APPLICATION_JSON)
            .body(result)
    }

    @GetMapping(
        "/samples/{sample}/services/{service}/files/{file:.+}",
        produces = [REPORT_MEDIA_TYPE_V1, MediaType.APPLICATION_OCTET_STREAM_VALUE, MediaType.APPLICATION_JSON_VALUE]
    )
    @Operation(summary = "결과지 다운로드", description = "조회된 결과지 주소를 다운로드 합니다.")
    suspend fun downloadReport(
        @RequestAttribute(ApiKeyAuthenticationFilter.CLIENT_INFO_ATTRIBUTE) clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        @PathVariable(name = "sample") sample: String,
        @PathVariable(name = "service") service: String,
        @PathVariable(name = "file") file: String,
    ): ResponseEntity<ByteArray> {
        val (orgFileName, bytes)= partnerRequestUseCase.downloadReport(clientInfo.organizationSerial, sample, service, file)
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

    companion object {
        const val REQUEST_MEDIA_TYPE_V1 = "application/vnd.request.v1"
        const val REQUEST_MEDIA_TYPE_V1_JSON = "application/vnd.request.v1+json"
        const val REQUEST_MEDIA_TYPE_V2_JSON = "application/vnd.request.v2+json"
        const val REPORT_MEDIA_TYPE_V1 = "application/vnd.report.v1"
    }
}
