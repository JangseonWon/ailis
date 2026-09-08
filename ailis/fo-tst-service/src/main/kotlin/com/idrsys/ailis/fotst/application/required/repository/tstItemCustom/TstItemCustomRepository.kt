package com.idrsys.ailis.fotst.application.required.repository.tstItemCustom

import com.idrsys.ailis.fotst.application.dto.query.TatInfo
import com.idrsys.ailis.fotst.domain.model.RbsTstItem
import java.time.LocalDate

interface TstItemCustomRepository {
    suspend fun fetchAndApplyCharges(tstItems: List<RbsTstItem>, custCd: String, tstReqDt: LocalDate)
    suspend fun findTatInfoMap(tstCds: List<String>, tstReqDt: LocalDate): Map<String, TatInfo>
}
