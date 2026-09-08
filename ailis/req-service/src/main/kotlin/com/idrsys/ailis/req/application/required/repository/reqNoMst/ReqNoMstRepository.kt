package com.idrsys.ailis.req.application.required.repository.reqNoMst

import java.time.LocalDate

/**
 * 의뢰번호 채번
 * - 영업소별/일자별 동시성 안전 채번
 */
interface ReqNoMstRepository {
    suspend fun getNextTstReqNo(targetDt: LocalDate, bzoffiCd: String): Long
}
