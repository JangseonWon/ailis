package com.idrsys.ailis.req.application.dto.query

import java.time.LocalDate
import java.time.LocalDateTime

data class PatientInfo(
    val patientId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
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
    val custCd: String?,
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
    // 테이블공통
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)

data class PatientListInfo(
    val patientId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val patNm: String?,
    val patBday: LocalDate?,
    val hospChartNo: String?,
    val tstReqStatCd: String?,
    val tstReqStatNm: String?,                                                 // service layer 에서 치환
    val directAcctCd: String,
    val directAcctNm: String?,
    val custCd: String,
    val custNm: String?,
    val patAge: Int?,
    val patGenderCd: String?,
    val bzoffiCd: String?,
    val bzoffiNm: String?,
    val memo: String?,
    val mediSbjtNm: String?,
    val drNm: String?,
    val sikRoom: String?,
    val creator: String,
    val createDtime: LocalDateTime,
)

data class PatientDetail(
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
    // 테이블공통
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)

data class PatientHstListInfo(
    val patientHstId: String,    // UUID
    val tstReqDivCd: String?,    // 의뢰구분(RQDV)
    val tstReqStatCd: String?,   // 의뢰상태(RQST)
    val tstReqDt: LocalDate,     // 접수일자
    val tstReqNo: Long,          // 접수번호
    val directAcctCd: String,    // 직접거래처코드
    val directAcctNm: String?,   // 직접거래처명   cust_mst name 치환
    val custCd: String?,         // 고객코드
    val custNm: String?,         // 고객명        cust_mst name 치환
    val patNm: String?,          // 수진자명
    val hstMemo: String?,       // 이력메모
    val workDtime: LocalDateTime    // 삭제일자
)

data class PatientDocumentStatusInfo(
    val tstReqDivCd: String?,
    val tstReqStatCd: String?,
    val tstReqDt: String?,
    val tstReqNo: String?,
    val patientId: String,
    val patNm: String?,
    val custCd: String,
    val custNm: String?,
    val directAcctCd: String,
    val directAcctNm: String?,
    val directAcctBar: String?,
    val bzoffiCd: String?,
    val bzoffiNm: String?,
    val atchFileGrupId: String?,
    val reqRegYn: Boolean?,
    val agmtRegYn: Boolean?,
    val tstItemId: String?,
    val tstCd: String?,
    val tstNm: String?,
    val files: List<PatientDocumentFileInfo>? = emptyList()
)

data class PatientDocumentFileInfo(
    val atchFileId: String?,
    val fileType: String?
)

data class TestRequestExcelInfo(
    val tstReqStatCd: String?,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val patNm: String?,
    val patBday: LocalDate?,
    val hospChartNo: String?,
    val directAcctCd: String,
    val directAcctNm: String? = null,
    val custCd: String,
    val custNm: String? = null,
    val tstCd: String,
    val tstNm: String?,
    val spcmCd: String?
)