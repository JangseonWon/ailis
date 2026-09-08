package com.idrsys.ailis.req.application.dto.request.tstItem

import java.time.LocalDate

data class ChargeMismatchSearchParam(
    val startDt: LocalDate,
    val endDt: LocalDate,
    val custCd: String? = null
)
