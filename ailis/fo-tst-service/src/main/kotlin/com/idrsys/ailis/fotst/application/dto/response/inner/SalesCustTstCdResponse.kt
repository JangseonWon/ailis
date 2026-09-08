package com.idrsys.ailis.fotst.application.dto.response.inner

data class SalesCustTstCdResponse(
    val custCd: String,
    val custTstCd: String,
    val tstCd: String?,
    val custTstNm: String? = null
)
