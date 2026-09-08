package com.idrsys.ailis.req.application.dto.request.amtChg

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 시검/취소 신규 등록 Command
 */
data class AmtChgRegisterCommand(
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val beforeChangePrice: BigDecimal?,
    val afterChangePrice: BigDecimal?,
    val priceChangeCd: String?,
    val oldTstReqDt: LocalDate?,
    val oldTstReqNo: Long?,
    val remark: String?,
    val beforeSupval: BigDecimal?,
    val beforeAddtax: BigDecimal?,
    val afterSupval: BigDecimal?,
    val afterAddtax: BigDecimal?
)

/**
 * 시검/취소 수정 Command
 * 의뢰 정보(tstReqDt, tstReqNo, tstCd)는 변경 불가 (PK)
 */
data class AmtChgUpdateCommand(
    val beforeChangePrice: BigDecimal?,
    val afterChangePrice: BigDecimal?,
    val priceChangeCd: String?,
    val oldTstReqDt: LocalDate?,
    val oldTstReqNo: Long?,
    val remark: String?,
    val beforeSupval: BigDecimal?,
    val beforeAddtax: BigDecimal?,
    val afterSupval: BigDecimal?,
    val afterAddtax: BigDecimal?
)

data class AmtChgApproveRequest(
    val amtChgId: String,
    val apprMemo: String? = null
)
