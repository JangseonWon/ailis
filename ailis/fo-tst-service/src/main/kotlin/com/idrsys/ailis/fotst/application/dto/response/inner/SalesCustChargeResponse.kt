package com.idrsys.ailis.fotst.application.dto.response.inner

import java.time.LocalDate

data class SalesCustChargeResponse(
    val custCd: String,
    val tstCd: String?,
    val applyStartDt: LocalDate?,
    val applyEndDt: LocalDate?,
    val stndPrice: Long?,
    val crcyCd: String?,
    val specialCharge: Long?,
    val supval: Long?,
    val addtax: Long?,
    val frgnAcctYn: Boolean
)
