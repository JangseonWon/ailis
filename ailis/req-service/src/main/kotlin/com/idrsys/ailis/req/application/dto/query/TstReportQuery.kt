package com.idrsys.ailis.req.application.dto.query

import java.time.LocalDate
import java.time.LocalDateTime

data class TstSubRstInfo(
    val tstSubCd: String,
    val tstRst: String?
)

data class TstReportInfo(
    val tstReportId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val transmissionId: String?,
    val memo: String?,
    val limsRcvDtime: LocalDateTime?,
    val rstShort: String?,
    val rstTxt: String?,
    val atchGrupId: String?,
    val rstUrl: String?,
    val deliveryYn: Boolean,
    val deliveryCd: String?,
    val deliveryDtime: LocalDateTime?,
    val deliverer: String?,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)
