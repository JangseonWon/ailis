package com.idrsys.ailis.base.application.dto.response


import java.time.LocalDateTime

data class BzValResponse(
    val bzValId: String,
    val cateCd: String,
    val itemVal01: String?,
    val itemVal02: String?,
    val itemVal03: String?,
    val itemVal04: String?,
    val itemVal05: String?,
    val itemVal06: String?,
    val itemVal07: String?,
    val itemVal08: String?,
    val itemVal09: String?,
    val itemVal10: String?,
    val useYn: Boolean,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)
