package com.idrsys.ailis.exgateway.adapter.web

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import com.idrsys.ailis.exgateway.application.dto.inner.*
import com.idrsys.ailis.exgateway.application.dto.request.RequestCommand
import com.idrsys.ailis.exgateway.application.dto.request.RequestSearchParam
import com.idrsys.ailis.exgateway.application.dto.response.RequestResponse
import com.idrsys.ailis.exgateway.application.usecase.LimsReportUseCase
import com.idrsys.ailis.exgateway.application.usecase.RequestUseCase
import com.idrsys.ailis.exgateway.infrastructure.security.ApiKeyAuthenticationFilter
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/labs/requests")
@Tag(name = "RequestController", description = "의뢰 CRUD API")
class RequestController(
    private val requestUseCase: RequestUseCase,
    private val limsReportUseCase: LimsReportUseCase,
    private val objectMapper: ObjectMapper
) {

    @PutMapping(
        "/{labsServiceSerial}/{labsSampleSerial}",
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [GCGENOME_MEDIA_TYPE]
    )
    @Operation(summary = "의뢰 등록", description = "의뢰 정보를 등록합니다.")
    suspend fun createRequest(
        @RequestAttribute(ApiKeyAuthenticationFilter.CLIENT_INFO_ATTRIBUTE) clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        @PathVariable labsServiceSerial: String,
        @PathVariable labsSampleSerial: String,
        @RequestBody rawBody: String
    ): RequestResponse {
        val request = objectMapper.readValue<RequestCommand>(rawBody)

        val createRequest = requestUseCase.createRequest(
            clientInfo,
            labsServiceSerial,
            labsSampleSerial,
            request,
            rawBody
        )
        return createRequest
    }

    @GetMapping(
        "/{labsServiceSerial}/{labsSampleSerial}",
        produces = [GCGENOME_MEDIA_TYPE]
    )
    @Operation(summary = "의뢰 조회", description = "의뢰 정보를 단건 조회합니다.")
    suspend fun getRequest(
        @RequestAttribute(ApiKeyAuthenticationFilter.CLIENT_INFO_ATTRIBUTE) clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        @PathVariable labsServiceSerial: String,
        @PathVariable labsSampleSerial: String
    ): RequestResponse {
        return requestUseCase.getRequest(clientInfo, labsServiceSerial, labsSampleSerial)
    }

    @PostMapping(
        "/search",
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [GCGENOME_MEDIA_TYPE]
    )
    @Operation(summary = "의뢰 검색", description = "의뢰 정보를 검색 조건으로 조회합니다.")
    suspend fun searchRequests(
        @RequestAttribute(ApiKeyAuthenticationFilter.CLIENT_INFO_ATTRIBUTE) clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        @RequestBody param: RequestSearchParam
    ): List<RequestResponse?> {
        val innerParam = InnerRequestSearchParam(
            custCd = clientInfo.organizationSerial,
            requestDataFrom = param.requestDataFrom,
            requestDataTo = param.requestDataTo,
            sample = param.sample?.let { SampleSearch(serial = it.serial?.toString()) },
            service = param.service?.let { ServiceSearch(serial = it.serial) },
            organization = param.organization?.let { OrganizationSearch(serial = it.serial) },
            patient = param.patient?.let { PatientSearch(serial = it.serial, name = it.name) }
        )
        return requestUseCase.searchRequests(innerParam)
    }

    @PatchMapping(
        "/{labsServiceSerial}/{labsSampleSerial}",
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [GCGENOME_MEDIA_TYPE]
    )
    @Operation(summary = "의뢰 수정", description = "의뢰 정보를 수정합니다.")
    suspend fun updateRequest(
        @RequestAttribute(ApiKeyAuthenticationFilter.CLIENT_INFO_ATTRIBUTE) clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        @PathVariable labsServiceSerial: String,
        @PathVariable labsSampleSerial: String,
        @RequestBody rawBody: String
    ): RequestResponse {
        val request = objectMapper.readValue<RequestCommand>(rawBody)

        return requestUseCase.updateRequest(
            clientInfo.organizationSerial,
            labsServiceSerial,
            labsSampleSerial,
            request,
            rawBody
        )
    }

    @DeleteMapping(
        "/{labsServiceSerial}/{labsSampleSerial}",
        produces = [GCGENOME_MEDIA_TYPE]
    )
    @Operation(summary = "의뢰 취소", description = "의뢰를 취소(논리 삭제) 합니다.")
    suspend fun deleteRequest(
        @RequestAttribute(ApiKeyAuthenticationFilter.CLIENT_INFO_ATTRIBUTE) clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        @PathVariable labsServiceSerial: String,
        @PathVariable labsSampleSerial: String
    ) {
        requestUseCase.deleteRequest(clientInfo.organizationSerial, labsServiceSerial, labsSampleSerial)
    }

    @PostMapping(
        "/{labsServiceSerial}/{labsSampleSerial}/resend",
        produces = [GCGENOME_MEDIA_TYPE]
    )
    @Operation(summary = "labs 결과 재전송", description = "GCLabs Genome API로 결과를 재전송합니다.")
    suspend fun resendRequest(
        @RequestAttribute(ApiKeyAuthenticationFilter.CLIENT_INFO_ATTRIBUTE) clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        @PathVariable labsServiceSerial: String,
        @PathVariable labsSampleSerial: String
    ) {
        val response = requestUseCase.getRequest(clientInfo, labsServiceSerial, labsSampleSerial)
        limsReportUseCase.resendGenomeApis(labsSampleSerial, response.service.code, "LIMS")
    }

    companion object {
        const val GCGENOME_MEDIA_TYPE = "application/vnd.gcgenome.v1+json"
    }
}
