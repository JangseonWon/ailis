package com.idrsys.ailis.fosales.application.dto.inner

import java.time.LocalDateTime

data class HpLoginUserResponse(
    val hpLoginUserId: String,
    val custMstId: String,
    val custCd: String,
    val hpCustDiv: String?,
    val loginId: String,
    val loginNm: String?,
    val loginPersonContact: String?,
    val useYn: Boolean,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime,
)
