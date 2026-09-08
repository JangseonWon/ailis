package com.idrsys.ailis.req.application.required.external

import com.idrsys.ailis.req.application.dto.response.inner.TestItemSpecimensResponse
import com.idrsys.ailis.req.application.dto.response.inner.TstServiceRefItemsResponse
import com.idrsys.ailis.req.application.dto.response.inner.TstServiceTstItemsResponse

/**
 * test-service 검사 관련 Client (Port)
 */
interface TstServicePort {
    suspend fun getSpecimensByTstCds(tstCds: List<String>? = null): List<TestItemSpecimensResponse>?

    suspend fun findTestItemByTestCode(tstCds: List<String>? = null): List<TstServiceTstItemsResponse>?

    suspend fun getRefValidationInfoByRefCds(refCds: List<String>): List<TstServiceRefItemsResponse>?
}

