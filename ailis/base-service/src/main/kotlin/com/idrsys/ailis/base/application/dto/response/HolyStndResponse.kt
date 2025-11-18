package com.idrsys.ailis.base.application.dto.response

import java.time.LocalDate

data class HolyStndResponse(
    val holyId: Long,
    val holyNm: String,
    val holyDt: LocalDate,
    val solarYn: Boolean?,
    val useYn: Boolean
)