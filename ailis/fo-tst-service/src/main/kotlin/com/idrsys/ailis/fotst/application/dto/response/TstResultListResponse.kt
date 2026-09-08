package com.idrsys.ailis.fotst.application.dto.response

import java.time.LocalDate

data class TstResultListResponse(
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val patNm: String?,
    val patBday: LocalDate?,
    val patGenderCd: String?,
    val hospChartNo: String?,
    val mediSbjtNm: String?,
    val tstReqStatCd: String?,
    val deliveryYn: Boolean?,
)
