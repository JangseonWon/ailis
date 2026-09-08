package com.idrsys.ailis.fotst.application.dto.response.external

import java.time.LocalDate

data class FoPatientListResponse(
    val patientId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val patBday: LocalDate?,
    val patNm: String?,
    val hospChartNo: String?,
    val tstReqStatCd: String?,
    val directAcctCd: String,
    val directAcctNm: String?,
    val custCd: String,
    val custNm: String?,
    val patAge: Int?,
    val patGenderCd: String?,
    val bzoffiCd: String?,
    val bzoffiNm: String?,
)
