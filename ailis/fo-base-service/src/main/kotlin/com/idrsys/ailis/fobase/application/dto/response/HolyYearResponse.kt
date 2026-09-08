package com.idrsys.ailis.fobase.application.dto.response

import java.time.LocalDate

data class HolyYearResponse(
    val holyId: Long,
    val holyNm: String,
    val holyDt: LocalDate,
    val applyYear: String,
    val useYn: Boolean
)
