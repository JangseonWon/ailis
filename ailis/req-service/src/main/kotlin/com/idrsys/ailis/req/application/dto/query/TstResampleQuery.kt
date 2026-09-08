package com.idrsys.ailis.req.application.dto.query

import java.time.LocalDate
import java.time.LocalDateTime

/**
 * tst_scm.rbs_tst_resample 한 행. 유니크 키는 (tstReqDt, tstReqNo, tstCd).
 */
data class TstResampleInfo(
    val tstResampleId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val resampleCd: String,
    val memo: String?,
    val resampleReqDtime: LocalDateTime,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)
