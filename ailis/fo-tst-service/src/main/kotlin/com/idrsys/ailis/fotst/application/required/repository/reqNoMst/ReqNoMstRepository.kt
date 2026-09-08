package com.idrsys.ailis.fotst.application.required.repository.reqNoMst

import java.time.LocalDate

interface ReqNoMstRepository {
    suspend fun getNextTstReqNo(targetDt: LocalDate, bzoffiCd: String): Long
}
