package com.idrsys.ailis.req.application.dto.query

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

data class AmtChgInfo(
    val amtChgId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val beforeChangePrice: BigDecimal?,
    val afterChangePrice: BigDecimal?,
    val priceChangeCd: String?,
    val tstItemSetYn: Boolean?,
    val apprInfoNo: Long?,
    val apprSubmsEmpNo: String?,
    val apprSubmsDtime: LocalDateTime?,
    val currApprSeq: Int?,
    val lastApprStatCd: String?,
    val apprLvlCd: String?,
    val oldTstReqDt: LocalDate?,
    val oldTstReqNo: Long?,
    val remark: String?,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime,
    // JOIN: rbs_patient
    val custCd: String?,
    val directAcctCd: String?,
    val patientNm: String?,
    // JOIN: bts_item
    val tstNm: String?,
    // JOIN: bts_stnd_charge
    val stndPrice: BigDecimal?,
    val supval: BigDecimal?,
    val addtax: BigDecimal?,
    // enrichment (set later by service)
    val custNm: String? = null,
    val directCustNm: String? = null,
    val demandCharge: BigDecimal? = null,
    val priceChangeNm: String? = null,
    val lastApprStatNm: String? = null,
    val apprLvlNm: String? = null,
    val creatorNm: String? = null,
    val currApproverNm: String? = null
)
