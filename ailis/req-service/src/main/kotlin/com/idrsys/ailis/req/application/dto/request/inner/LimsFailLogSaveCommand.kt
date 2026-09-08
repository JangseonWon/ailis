package com.idrsys.ailis.req.application.dto.request.inner

import java.time.LocalDate

data class LimsFailLogSaveCommand(
    val tstItemId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val sendJson: String,
    val errorResponse: String?,
    val httpStatus: Int?,
    val nullFields: String?       // JSON 배열 문자열: [{"field":"mrn","label":"차트번호"}, ...]
)
