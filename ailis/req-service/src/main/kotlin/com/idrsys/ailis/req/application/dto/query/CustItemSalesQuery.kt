package com.idrsys.ailis.req.application.dto.query

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

data class CustItemSalesInfo(
    val tstItemId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val tstNm: String?,
    val tstLargeCateCd: String?,
    val tstMediumCateCd: String?,
    val insuApplyCd: String?,
    val demandCharge: BigDecimal?,
    val supval: BigDecimal?,
    val addtax: BigDecimal?,
    val labsPrice: BigDecimal?,
    val directAcctBar: String?,
    val custCd: String?,
    val patNm: String?,
    val tstReqDivCd: String?,
    val limsTatDt: LocalDate?,
    val limsRcvDtime: LocalDateTime?,
    val rstShort: String?,
    val rstTxt: String?,
    val atchGrupId: String?,
    val reqCanYn: Boolean?,
    // sales-service enrichment 후 채울 필드
    var custNm: String? = null,
    var custTstCd: String? = null,
    var bzoffiCd: String? = null,
    var branchCd: String? = null,
    var branchNm: String? = null,
    var bzoffiNm: String? = null,
    var empUserNm: String? = null,
    var empUserTelNo: String? = null,
    var custTypeCd: String? = null,
    var bizrno: String? = null,
)
