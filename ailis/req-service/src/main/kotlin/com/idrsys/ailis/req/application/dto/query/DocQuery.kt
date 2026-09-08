package com.idrsys.ailis.req.application.dto.query

import java.time.LocalDate
import java.time.LocalDateTime

data class DocInfo(
    val docId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val atchGrupId: String,
    val creator: String,
    val createDtime: LocalDateTime
)
