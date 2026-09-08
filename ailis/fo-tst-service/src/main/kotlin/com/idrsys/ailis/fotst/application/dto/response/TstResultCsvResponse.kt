package com.idrsys.ailis.fotst.application.dto.response

import java.time.LocalDate

data class TstResultCsvResponse(
    val tstReqDt: LocalDate,
    val hospChartNo: String?,
    val memo: String?,
    val patNm: String?,
    val tstCd: String,
    val tstNm: String,
    val tstRst: String?,
    val tstFileCd: String,
)
