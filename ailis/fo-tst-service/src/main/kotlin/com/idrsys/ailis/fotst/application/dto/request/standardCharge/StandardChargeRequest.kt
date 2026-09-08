package com.idrsys.ailis.fotst.application.dto.request.standardCharge

import java.math.BigDecimal
import java.time.LocalDate

data class StandardChargeRegisterRequest(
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
    val addtax: BigDecimal
)

data class StandardChargeUpdateRequest(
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
    val addtax: BigDecimal
)
