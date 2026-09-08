package com.idrsys.ailis.fosales.application.dto.request

data class HpLoginUserCommand(
    val hpCustDiv: String?,
    val loginId: String,
    val loginPswd: String?,
    val loginNm: String?,
    val loginPersonContact: String?,
    val useYn: Boolean = true,
)
