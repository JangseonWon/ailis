package com.idrsys.ailis.req.application.required.repository.amtChg

import com.idrsys.ailis.req.domain.model.AmtChg
import java.time.LocalDate

interface AmtChgRepository {
    suspend fun save(amtChg: AmtChg): AmtChg
    suspend fun findById(id: String): AmtChg?
    suspend fun findByTstReqDtAndTstReqNoAndTstCd(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String
    ): AmtChg?
}
