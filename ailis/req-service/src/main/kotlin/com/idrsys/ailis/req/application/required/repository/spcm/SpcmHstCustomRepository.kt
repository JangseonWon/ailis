package com.idrsys.ailis.req.application.required.repository.spcm

import java.time.LocalDate

interface SpcmHstCustomRepository {
    suspend fun deleteByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Int
}