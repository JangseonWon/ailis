package com.idrsys.ailis.req.application.dto.response

import java.time.LocalDate
import java.time.LocalDateTime

data class NullFieldInfo(val field: String, val label: String)

data class LimsFailLogResponse(
    val limsFailId: String,
    val tstItemId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val sendJson: String?,
    val errorResponse: String?,
    val httpStatus: Int?,
    val nullFields: List<NullFieldInfo>?,
    val resolvedYn: Boolean,
    val createDtime: LocalDateTime
)
