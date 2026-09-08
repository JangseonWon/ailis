package com.idrsys.ailis.fotst.application.dto.response

import java.time.LocalDate
import java.time.LocalDateTime

data class TstResultDetailResponse(
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val patNm: String?,
    val patBday: LocalDate?,
    val hospChartNo: String?,
    val mediSbjtNm: String?,
    val drNm: String?,
    val custCd: String,
    val custNm: String?,
    val midReportDtime: LocalDateTime?,
    val finalReportDtime: LocalDateTime?,
)
