package com.idrsys.ailis.fotst.application.dto.response

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

data class StandardChargeResponse(
    val stndChargeId: String,
    val tstCd: String,
    val applyStartDt: LocalDate,
    val applyEndDt: LocalDate,
    val insuCd: String?,
    val insuCateNo: String?,
    val relatValuePoint: BigDecimal?,
    val insurePrice: BigDecimal,
    val qladCharge: BigDecimal,
    val stndPrice: BigDecimal,
    val lowestCharge: BigDecimal,
    val qladCd: String?,
    val relatValueQladPoint: BigDecimal,
    val outputInsuCd: String?,
    val totalQladCharge: BigDecimal,
    val supval: BigDecimal,
    val addtax: BigDecimal,
    val creator: String,
    val createDtime: LocalDateTime
)
