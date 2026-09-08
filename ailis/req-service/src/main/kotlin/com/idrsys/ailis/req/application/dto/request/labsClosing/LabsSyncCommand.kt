package com.idrsys.ailis.req.application.dto.request.labsClosing

import java.time.LocalDate

data class LabsSyncCommand(
    val startDt: LocalDate,
    val endDt: LocalDate,
    val custCd: String? = null,
)
