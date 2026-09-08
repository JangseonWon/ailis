package com.idrsys.ailis.req.application.dto.request.patient

import java.time.LocalDate
import java.time.LocalDateTime

data class PatientUpdateCommand(
    val tstReqPathCd: String?,
    val tstReqDivCd: String?,
    val tstReqStatCd: String?,
    val patNm: String?,
    val patRrn1: String?,
    val patGenderCd: String?,
    val patBday: LocalDate?,
    val patAge: Int?,
    val patEmail: String?,
    val directAcctCd: String,
    val directAcctBar: String?,
    val custCd: String,
    val hospChartNo: String?,
    val memo: String?,
    val reportLanCd: String,
    val remark: String?,
    val reqRegYn: Boolean,
    val agmtRegYn: Boolean,
    val mediSbjtNm: String?,
    val drNm: String?,
    val sikRoom: String?,
    val spcmTakeDt: LocalDate?,
    val spcmCnt: Int?
    // atchFileGrupId는 전용 PATCH 엔드포인트로만 수정 가능
)

data class PatientFileGroupUpdateCommand(
    val fileGroupId: String?,
    val reqRegYn: Boolean? = null,
    val agmtRegYn: Boolean? = null,
)

data class PatientBatchLookupKey(
    val tstReqDt: java.time.LocalDate,
    val tstReqNo: Long
)