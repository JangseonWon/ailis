package com.idrsys.ailis.req.application.dto.query

import java.time.LocalDate
import java.time.LocalDateTime

data class TstTrnInfo(
    val tstTrnId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: String,
    val tstReqStatCd: String,
    val patientHstId: String,
    val creator: String,
    val createDtime: LocalDateTime
)
