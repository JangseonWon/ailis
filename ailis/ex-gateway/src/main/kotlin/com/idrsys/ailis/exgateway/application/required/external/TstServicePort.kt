package com.idrsys.ailis.exgateway.application.required.external

import com.idrsys.ailis.exgateway.application.dto.inner.*
import kotlinx.coroutines.flow.Flow

/**
 * TST Service Port - 검사 정보 조회를 위한 외부 서비스 포트
 */
interface TstServicePort {

    suspend fun findTstItem(tstCd: String): TestItemResponse?

    suspend fun findRefItemByTstCd(tstCd: String): Flow<TestItemRefResponse>?

    suspend fun findRefItemByRefItemCode(refItemCds: List<String>? = null): List<TstServiceRefItemsResponse>?

    suspend fun findRefItemDetailByRefItemCode(refItemCds: List<String>? = null): List<TestItemRefDetailItemsResponse>?

    suspend fun findSpecimenByTstCd(tstCd: String): Flow<TestItemSpecimenListResponse>

    /**
     * 검사 단건 조회 (검사 식별자로)
     * @param serviceSerial 의료재단 검사 식별자
     * @return 검사 정보 (없으면 null)
     */
    suspend fun getServiceBySerial(serviceSerial: String): InnerServiceResponse?
}
