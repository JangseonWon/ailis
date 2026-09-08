package com.idrsys.ailis.exgateway.adapter.web

import com.idrsys.ailis.exgateway.application.dto.request.ServiceSearchRequest
import com.idrsys.ailis.exgateway.application.dto.response.ServiceResponse
import com.idrsys.ailis.exgateway.application.usecase.ServiceUseCase
import com.idrsys.ailis.exgateway.infrastructure.security.ApiKeyAuthenticationFilter
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/labs/services")
@Tag(name = "ServiceController", description = "검사 조회 API")
class ServiceController(
    private val serviceUseCase: ServiceUseCase
) {

    @PostMapping(
        "/search",
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [GCGENOME_MEDIA_TYPE]
    )
    @Operation(summary = "검사 검색", description = "계약된 검사 정보를 조회합니다.")
    suspend fun searchServices(
        @RequestAttribute(ApiKeyAuthenticationFilter.CLIENT_INFO_ATTRIBUTE) clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        @RequestBody request: ServiceSearchRequest
    ): List<ServiceResponse> {
        return serviceUseCase.searchServices(clientInfo.organizationSerial, request)
    }

    companion object {
        const val GCGENOME_MEDIA_TYPE = "application/vnd.gcgenome.v1+json"
    }
}
