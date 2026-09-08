package com.idrsys.ailis.fotst.application.dto.response

import java.time.LocalDate
import java.time.LocalDateTime

data class PatientListResponse(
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
    val memo: String?,
    val mediSbjtNm: String?,
    val drNm: String?,
    val sikRoom: String?,
    val creator: String,
    val createDtime: LocalDateTime,
    val bzoffiCd: String?,
    val bzoffiNm: String?
)

data class PatientDetailResponse(
    val patientId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstReqPathCd: String?,
    val tstReqDivCd: String?,
    val tstReqStatCd: String?,
    val patNm: String?,
    val patRrn1: String?,
    val patRrn2: String?,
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
    val spcmCnt: Int?,
    val atchFileGrupId: String?,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)

data class PatientFileGroupUpdateResponse(
    val patientId: String
)

data class PatientDocumentStatusResponse(
    val tstReqDivCd: String?,
    val tstReqStatCd: String?,
    val tstReqDt: String?,
    val tstReqNo: String?,
    val patientId: String,
    val patNm: String?,
    val custCd: String?,
    val custNm: String?,
    val directAcctCd: String?,
    val directAcctNm: String?,
    val bzoffiCd: String?,
    val bzoffiNm: String?,
    val atchFileGrupId: String?,
    val reqRegYn: Boolean?,
    val agmtRegYn: Boolean?,
    val files: List<PatientDocumentFileDto> = emptyList()
)

data class PatientDocumentFileDto(
    val atchFileId: String,
    val addInfoCd: String
)
