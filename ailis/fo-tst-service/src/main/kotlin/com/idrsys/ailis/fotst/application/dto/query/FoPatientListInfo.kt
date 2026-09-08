package com.idrsys.ailis.fotst.application.dto.query

import java.time.LocalDate

data class FoPatientListInfo(
    val patientId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val patBday: LocalDate?,
    val patNm: String?,
    val hospChartNo: String?,
    val tstReqStatCd: String?,
    val directAcctCd: String,
    val custCd: String,
    val patAge: Int?,
    val patGenderCd: String?,
)
