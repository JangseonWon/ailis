package com.idrsys.ailis.base.application.dto.response

import java.time.LocalDateTime

data class SmsEmailTmplMgmtResponse(
    val tmplId: Long,
    val tmplDivCd: String?,
    val tmplTitle: String?,
    val tmplCont: String?,
    val useYn: Boolean,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)
