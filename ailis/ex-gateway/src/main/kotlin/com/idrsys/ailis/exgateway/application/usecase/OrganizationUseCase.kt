package com.idrsys.ailis.exgateway.application.usecase

import com.idrsys.ailis.exgateway.application.dto.request.OrganizationCommand
import com.idrsys.ailis.exgateway.application.dto.request.OrganizationSearchParam
import com.idrsys.ailis.exgateway.application.dto.response.OrganizationResponse
import com.idrsys.ailis.exgateway.infrastructure.security.ApiKeyAuthenticationFilter

/**
 * 거래처 CRUD UseCase
 */
interface OrganizationUseCase {

    /**
     * 거래처 등록
     * @param labsOrganizationSerial 의료재단 기관 식별자
     * @param command 등록 요청
     * @return 생성된 거래처 정보
     */
    suspend fun createOrganization(
        clientInfo: ApiKeyAuthenticationFilter.ClientInfo,
        labsOrganizationSerial: String,
        command: OrganizationCommand
    ): OrganizationResponse

    /**
     * 거래처 단건 조회
     * @param labsOrganizationSerial 의료재단 기관 식별자
     * @return 거래처 정보
     */
    suspend fun getOrganization(labsOrganizationSerial: String): OrganizationResponse

    /**
     * 거래처 검색
     * @param param 검색 조건
     * @return 거래처 목록
     */
    suspend fun searchOrganizations(authId: String, param: OrganizationSearchParam): List<OrganizationResponse>

    /**
     * 거래처 삭제
     * @param labsOrganizationSerial 의료재단 기관 식별자
     */
    suspend fun deleteOrganization(labsOrganizationSerial: String)
}
