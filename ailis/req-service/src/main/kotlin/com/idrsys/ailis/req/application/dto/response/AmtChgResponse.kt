package com.idrsys.ailis.req.application.dto.response

import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

data class AmtChgListResponse(
    val amtChgId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val tstNm: String?,
    val custCd: String?,
    val custNm: String?,
    val directCustNm: String?,
    val patientNm: String?,
    val stndPrice: BigDecimal?,
    val demandCharge: BigDecimal?,
    val supval: BigDecimal?,
    val addtax: BigDecimal?,
    val beforeChangePrice: BigDecimal?,
    val afterChangePrice: BigDecimal?,
    val priceChangeCd: String?,
    val priceChangeNm: String?,
    val remark: String?,
    val oldTstReqDt: LocalDate?,
    val oldTstReqNo: Long?,
    val apprLvlCd: String?,
    val apprLvlNm: String?,
    val currApprSeq: Int?,
    val apprInfoNo: Long?,
    val apprSubmsDtime: LocalDateTime?,
    val lastApprStatCd: String?,
    val lastApprStatNm: String?,
    val creator: String?,
    val creatorNm: String?,
    val createDtime: LocalDateTime?,
    val currApproverNm: String?,
    // 권한 플래그
    val canApproveThisItem: Boolean = false,
    val canDeleteThisItem: Boolean = false
)

data class ApprovalLineResponse(
    val apprSeq: Int,
    val apprPersonEmpNo: String,
    val deptNm: String?,
    val userNm: String?,
    val jbpoNm: String?
)

/**
 * 시검/취소 상세 조회 Response
 */
data class AmtChgDetailResponse(
    val amtChgId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val tstNm: String?,
    val beforeChangePrice: BigDecimal?,
    val afterChangePrice: BigDecimal?,
    val priceChangeCd: String?,
    val oldTstReqDt: LocalDate?,
    val oldTstReqNo: Long?,
    val remark: String?,
    val beforeSupval: BigDecimal?,
    val beforeAddtax: BigDecimal?,
    val afterSupval: BigDecimal?,
    val afterAddtax: BigDecimal?,
    val lastApprStatCd: String?,
    val creator: String?
)
