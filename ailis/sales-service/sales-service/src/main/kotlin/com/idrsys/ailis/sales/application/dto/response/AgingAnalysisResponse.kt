package com.idrsys.ailis.sales.application.dto.response

import com.idrsys.web.excel.ExcelColumn
import java.math.BigDecimal

/**
 * Aging Analysis Response DTO
 *
 * 대표거래처별 채권연령 분석 결과
 */
data class AgingAnalysisResponse(
    val rprsCustCd: String,
    val rprsCustNm: String,
    val monthlyDemands: Map<String, BigDecimal>,
    val avgDemandCharge: BigDecimal,
    val avgCollectAmt: BigDecimal,
    val currentBalance: BigDecimal,
)

/**
 * Aging Analysis Excel Row DTO
 *
 * 엑셀 다운로드용 — 동적 월 컬럼은 서비스에서 직접 처리
 */
data class AgingAnalysisExcelRow(
    @ExcelColumn("고객코드") val rprsCustCd: String?,
    @ExcelColumn("고객명") val rprsCustNm: String?,
    val monthlyValues: Map<String, BigDecimal?>,
    @ExcelColumn("기간내 평균매출액") val avgDemandCharge: BigDecimal?,
    @ExcelColumn("기간내 평균수금액") val avgCollectAmt: BigDecimal?,
    @ExcelColumn("현재 미수금") val currentBalance: BigDecimal?,
)
