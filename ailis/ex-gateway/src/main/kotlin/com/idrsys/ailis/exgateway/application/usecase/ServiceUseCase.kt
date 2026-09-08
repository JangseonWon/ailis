package com.idrsys.ailis.exgateway.application.usecase

import com.idrsys.ailis.exgateway.application.dto.request.ServiceSearchRequest
import com.idrsys.ailis.exgateway.application.dto.response.ServiceResponse

/**
 * 검사 조회 UseCase
 */
interface ServiceUseCase {

    /**
     * 검사 검색
     * @param request 검색 조건
     * @return 검사 목록
     */
    suspend fun searchServices(custCd: String, request: ServiceSearchRequest): List<ServiceResponse>
}
