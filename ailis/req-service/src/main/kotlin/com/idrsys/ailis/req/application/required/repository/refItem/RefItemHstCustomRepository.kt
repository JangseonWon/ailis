package com.idrsys.ailis.req.application.required.repository.refItem

import java.time.LocalDate

interface RefItemHstCustomRepository {
    suspend fun deleteByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Int
}