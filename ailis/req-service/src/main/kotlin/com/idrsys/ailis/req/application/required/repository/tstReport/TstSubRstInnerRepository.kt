package com.idrsys.ailis.req.application.required.repository.tstReport

import com.idrsys.ailis.req.application.dto.query.TstSubRstInfo
import com.idrsys.ailis.req.application.dto.request.tstReport.TstSubRstItemCommand
import java.time.LocalDate

interface TstSubRstInnerRepository {
    suspend fun findAllByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): List<TstSubRstInfo>

    suspend fun upsertAll(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        items: List<TstSubRstItemCommand>,
        updater: String
    )

    /** 마스터(bts_item_sub)에 존재하지 않는 tst_sub_cd 목록 반환 */
    suspend fun findInvalidSubCds(tstCd: String, tstSubCds: List<String>): List<String>
}
