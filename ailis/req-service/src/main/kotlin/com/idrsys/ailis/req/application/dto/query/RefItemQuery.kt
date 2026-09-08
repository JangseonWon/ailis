package com.idrsys.ailis.req.application.dto.query

import java.time.LocalDate
import java.time.LocalDateTime

data class RefItemInfo(
    val refItemId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val refCd: String,
    val refNm: String,
    val refCont: String,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)
