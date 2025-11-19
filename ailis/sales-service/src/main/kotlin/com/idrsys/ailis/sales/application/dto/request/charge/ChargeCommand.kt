package com.idrsys.ailis.sales.application.dto.request.charge

import java.time.LocalDate
import java.time.LocalDateTime

data class ChargeCommand(
    val custMstId: String? = null,
    val custCd: String,
    val applyStartDt: LocalDate,
    val applyEndDt: LocalDate,
    val tstCd: String,
    val crcyCd: String,
    val stndPrice: Long? = null,
    val specialCharge: Long,
    val supval: Long? = null,
    val addtax: Long? = null,
    val remark: String? = null,
    val apprInfoId: String? = null,
    val currApprSeq: Int? = null,
    val apprSubmsEmpNo: String? = null,
    val apprSubmsDtime: LocalDateTime? = null,
    val lastApprStatCd: String,
    val apprLvlCd: String? = null,
)
