package com.idrsys.ailis.req.application.required.repository.geneTstRst

import com.idrsys.ailis.req.domain.model.GeneTstRst
import java.time.LocalDate

interface GeneTstRstRepository {
    suspend fun saveAll(entities: List<GeneTstRst>)
    suspend fun deleteAllByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String)
}
