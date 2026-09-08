package com.idrsys.ailis.req.application.dto.query

import java.math.BigDecimal
import java.time.LocalDate

data class LabsClosingSummaryInfo(
    val tstReqDt: String,
    val labsReqAmt: BigDecimal,
    val genomeAmt: BigDecimal,
    val difExceptCancel: BigDecimal,
    val difIncludeCancel: BigDecimal,
)

data class LabsClosingDetailInfo(
    val apiReqStgId: String,
    val custTstReqNo: String,
    val custTstCd: String,
    val labsPrice: BigDecimal?,
    val reqCanYn: Boolean?,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val genomePrice: BigDecimal?,
    val tstReqStatCd: String?,
    val diffAmt: BigDecimal?,
)

data class LabsApiItem(
    val reqno: String,
    val itemcd: String,
    val itmamt: BigDecimal,
    val stepri: BigDecimal,
    val canyn: String,
)
