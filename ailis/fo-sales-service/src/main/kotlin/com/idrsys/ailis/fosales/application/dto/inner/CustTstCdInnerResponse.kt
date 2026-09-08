package com.idrsys.ailis.fosales.application.dto.inner

data class CustTstCdInnerResponse(
    val custCd: String,
    val custTstCd: String,
    val tstCd: String?,
    val custTstNm: String? = null
)
