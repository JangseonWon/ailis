package com.idrsys.ailis.req.application.dto.response

import java.time.LocalDate
import java.time.LocalDateTime

data class TstSubRstItemResponse(
    val tstSubCd: String,
    val tstRst: String?
)

data class TstReportResponse(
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
    val updateDtime: LocalDateTime,
    val subResults: List<TstSubRstItemResponse>?
)

data class TstItemStatusResponse(
    val tstReqStatCd: String?,
    val closingCd: String? = null
)
