package com.idrsys.ailis.base.application.dto.request.smsEmailTmplMgmt

data class SmsEmailTmplMgmtCommand(
    val tmplDivCd: String,
    val tmplTitle: String,
    val tmplCont: String,
    val useYn: Boolean = true
)