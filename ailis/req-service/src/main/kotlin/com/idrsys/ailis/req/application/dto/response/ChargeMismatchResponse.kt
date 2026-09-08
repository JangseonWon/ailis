package com.idrsys.ailis.req.application.dto.response

import java.math.BigDecimal
import java.time.LocalDate

data class ChargeMismatchResponse(
    val tstItemId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val tstNm: String,
    val custCd: String,
    val currentDemandCharge: BigDecimal,
    val currentSupval: BigDecimal,
    val currentAddtax: BigDecimal,
    val newDemandCharge: BigDecimal,
    val newSupval: BigDecimal,
    val newAddtax: BigDecimal
)
