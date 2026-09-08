package com.idrsys.ailis.req.application.dto.request.inner

import java.math.BigDecimal
import java.time.LocalDate

/**
 * TstItem closing request (Inner API for sales-service)
 *
 * Used to update test items with closing information when demand is created
 */
data class TstItemClosingRequest(
    val custCds: List<String>,          // 직접거래처코드 목록 (billingKey + 구성 병원 custCd)
    val startDt: LocalDate,             // 의뢰시작일
    val endDt: LocalDate,               // 의뢰종료일
    val exrtId: Long? = null,           // 환율ID (선택)
    val stndExrt: BigDecimal? = null,   // 환율값  (선택한 환율ID의 실제 값)
    val closingMemo: String? = null,    // 마감 메모 (선택)
    val tstReqDivCd: String? = null,    // "RQDV_PR" or "NON_PR" 그룹 필터
    val crcyCd: String? = null,         // 통화코드 필터 (e.g. "CRCY_USD")
)

/**
 * TstItem closing response (Inner API for sales-service)
 *
 * Returns the number of test items updated with closing information
 */
data class TstItemClosingResponse(
    val updatedCount: Int,
)

/**
 * TstItem closing release request (Inner API for sales-service)
 *
 * Used to release test items from closing when demand is cancelled
 */
data class TstItemClosingReleaseRequest(
    val custCds: List<String>,          // 직접거래처코드 목록 (billingKey + 구성 병원 custCd)
    val startDt: LocalDate,             // 의뢰시작일
    val endDt: LocalDate,               // 의뢰종료일
    val tstReqDivCd: String? = null,    // "RQDV_PR" or "NON_PR" 그룹 필터
    val crcyCd: String? = null,         // 통화코드 필터 (e.g. "CRCY_USD")
)

/**
 * TstItem closing release response (Inner API for sales-service)
 *
 * Returns the number of test items released from closing
 */
data class TstItemClosingReleaseResponse(
    val releasedCount: Int,
)
