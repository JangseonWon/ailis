package com.idrsys.ailis.sales.application.dto.request.billing

import io.swagger.v3.oas.annotations.media.Schema
import java.time.YearMonth

/**
 * Aging Analysis Search Parameters
 *
 * 채권연령 분석 검색 조건
 */
data class AgingAnalysisSearchParam(
    @field:Schema(description = "시작월", example = "2026-01")
    val startMonth: YearMonth,
    @field:Schema(description = "종료월", example = "2026-08")
    val endMonth: YearMonth,
    @field:Schema(description = "고객코드", example = "GC001")
    val custCd: String? = null,
    @field:Schema(description = "미수금 0원 제외", example = "false")
    val excludeZeroBalance: Boolean = false,
)
