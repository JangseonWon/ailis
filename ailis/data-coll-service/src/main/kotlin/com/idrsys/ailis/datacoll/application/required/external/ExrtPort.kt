package com.idrsys.ailis.datacoll.application.required.external

import com.idrsys.ailis.datacoll.domain.model.exrt.ExrtInfo
import kotlinx.coroutines.flow.Flow

/**
 * 한국수출입은행 환율 API Port
 *
 * 외부 시스템: Korea Eximbank Open API
 */
interface ExrtPort {
    /**
     * 특정 날짜의 환율 정보 조회
     *
     * @param searchDate 조회 날짜 (yyyyMMdd 형식)
     * @return 환율 정보 Flow (여러 통화 반환)
     */
    fun fetchExrtData(searchDate: String): Flow<ExrtInfo>
}
