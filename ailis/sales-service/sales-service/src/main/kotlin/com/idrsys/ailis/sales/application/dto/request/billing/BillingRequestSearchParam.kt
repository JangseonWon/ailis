package com.idrsys.ailis.sales.application.dto.request.billing

import io.swagger.v3.oas.annotations.Parameter
import java.time.LocalDate

/**
 * Billing Request Search Parameters
 *
 * Parameters for querying billing request details
 */
data class BillingRequestSearchParam(
    @Parameter(description = "고객코드 (= 직접거래처코드)", required = true)
    val custCd: String,

    @Parameter(description = "의뢰 시작일", required = true)
    val startDt: LocalDate,

    @Parameter(description = "의뢰 종료일", required = true)
    val endDt: LocalDate,

    @Parameter(description = "청구 ID (특정 청구 건의 의뢰내역 조회 시)", required = false)
    val demandId: String? = null,

    @Parameter(description = "마감코드 (CLCD_Y: 마감, CLCD_N: 미마감)", required = false)
    val closingCd: String? = null,

    @Parameter(description = "의뢰구분코드 (RQDV_PR: 선수금, RQDV_NR: 일반)", required = false)
    val tstReqDivCd: String? = null,

    @Parameter(description = "통화코드 (CRCY_KRW, CRCY_USD 등)", required = false)
    val crcyCd: String? = null,

    @Parameter(description = "해외거래처 여부 (true: 해외, false: 국내)", required = false)
    val frgnAcctYn: Boolean = false,

    @Parameter(description = "취소건 포함 여부 (true: 포함, false: 제외)", required = false)
    val includeCancelled: Boolean = false
)
