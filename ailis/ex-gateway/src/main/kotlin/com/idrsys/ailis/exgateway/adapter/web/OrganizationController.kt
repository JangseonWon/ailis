package com.idrsys.ailis.exgateway.adapter.web

import com.idrsys.ailis.exgateway.application.dto.request.OrganizationCommand
import com.idrsys.ailis.exgateway.application.dto.request.OrganizationSearchParam
import com.idrsys.ailis.exgateway.application.dto.response.OrganizationResponse
import com.idrsys.ailis.exgateway.application.usecase.OrganizationUseCase
import com.idrsys.ailis.exgateway.infrastructure.security.ApiKeyAuthenticationFilter
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/labs/organizations")
@Tag(name = "OrganizationController", description = "거래처 CRUD API")
class OrganizationController(
    private val organizationUseCase: OrganizationUseCase
) {

    @PutMapping(
        "/{labsOrganizationSerial}",
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [GCGENOME_MEDIA_TYPE]
    )
    @Operation(summary = "거래처 등록", description = "거래처 정보를 등록합니다.")
    suspend fun createOrganization(
        @RequestAttribute(ApiKeyAuthenticationFilter.CLIENT_INFO_ATTRIBUTE) clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        @PathVariable labsOrganizationSerial: String,
        @RequestBody command: OrganizationCommand
    ): OrganizationResponse {
        return organizationUseCase.createOrganization(clientInfo, labsOrganizationSerial, command)
    }

    @GetMapping(
        "/{labsOrganizationSerial}",
        produces = [GCGENOME_MEDIA_TYPE]
    )
    @Operation(summary = "거래처 조회", description = "거래처 정보를 단건 조회합니다.")
    suspend fun getOrganization(
        @PathVariable labsOrganizationSerial: String
    ): OrganizationResponse {
        return organizationUseCase.getOrganization(labsOrganizationSerial)
    }

    // 수정 필요 영업소명으로 검색하는 부분의 보완이 필요함
    @PostMapping(
        "/search",
        consumes = [MediaType.APPLICATION_JSON_VALUE],
        produces = [GCGENOME_MEDIA_TYPE]
    )
    @Operation(summary = "거래처 검색", description = "거래처 정보를 검색 조건으로 조회합니다.")
    suspend fun searchOrganizations(
        @RequestAttribute(ApiKeyAuthenticationFilter.CLIENT_INFO_ATTRIBUTE) clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        @RequestBody param: OrganizationSearchParam
    ): List<OrganizationResponse> {
        return organizationUseCase.searchOrganizations(clientInfo.custMstId, param)
    }

    @DeleteMapping(
        "/{labsOrganizationSerial}",
        produces = [GCGENOME_MEDIA_TYPE]
    )
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "거래처 삭제", description = "거래처 정보를 삭제합니다.")
    suspend fun deleteOrganization(
        @PathVariable labsOrganizationSerial: String
    ) {
        organizationUseCase.deleteOrganization(labsOrganizationSerial)
    }

    companion object {
        const val GCGENOME_MEDIA_TYPE = "application/vnd.gcgenome.v1+json"
    }
}
