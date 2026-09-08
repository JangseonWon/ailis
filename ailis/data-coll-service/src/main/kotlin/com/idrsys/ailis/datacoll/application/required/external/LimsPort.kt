package com.idrsys.ailis.datacoll.application.required.external

import com.idrsys.ailis.datacoll.domain.model.lims.LimsRequestDto

/**
 * LIMS 외부 API Port
 *
 * Endpoint: PUT {lims.api.url}/requests
 */
interface LimsPort {
    /**
     * LIMS에 검사 의뢰 데이터 전송
     *
     * @param requests 전송할 검사 의뢰 목록
     */
    suspend fun sendRequests(requests: List<LimsRequestDto>)
}
