package com.idrsys.ailis.req.application.required.repository.tstTrn

import java.time.LocalDate

interface TstTrnCustomRepository {
    suspend fun deleteByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Int
}
