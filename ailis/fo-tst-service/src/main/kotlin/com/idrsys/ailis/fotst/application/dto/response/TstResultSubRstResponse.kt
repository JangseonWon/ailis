package com.idrsys.ailis.fotst.application.dto.response

import java.time.LocalDate

data class TstResultSubRstResponse(
    val tstSubCd: String,
    val tstRst: String?,
    val beforeTstYn: Boolean?,
    val beforeTstDt: LocalDate?,
    val beforeTstRst: String?,
)
