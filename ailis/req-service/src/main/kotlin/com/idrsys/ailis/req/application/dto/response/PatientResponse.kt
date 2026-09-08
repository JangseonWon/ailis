package com.idrsys.ailis.req.application.dto.response

import java.time.LocalDate
import java.time.LocalDateTime

// 수진자 목록
data class PatientListResponse(
    val patientId: String,       // UUID
    val tstReqDt: LocalDate,     // 접수일자
    val tstReqNo: Long,          // 접수번호
    val patBday: LocalDate?,     // 생년월일
    val patNm: String?,          // 수진자명
    val hospChartNo: String?,    // 차트번호
    val tstReqStatCd: String?,   // 의뢰상태(RQST)
    val tstReqStatNm: String?,   // 의뢰상태명
    val directAcctCd: String,    // 직접거래처코드
    val directAcctNm: String?,   // 직접거래처명   cust_mst name 치환
    val custCd: String,          // 고객코드
    val custNm: String?,         // 고객명        cust_mst name 치환
    val patAge: Int?,            // 나이
    val patGenderCd: String?,    // 성별 코드
    val memo: String?,           // 메모
    val mediSbjtNm: String?,     // 산과
    val drNm: String?,           // 의사
    val sikRoom: String?,        // 병동
    val creator: String,         // 생성자
    val createDtime: LocalDateTime, // 생성일시
    // (inner 조건: req_scm.rbs_patient.cust_cd = sales_scm.scs_cust_mst.cust_cd
    // and sales_scm.scs_cust_mst.bzoffi_cd = base_scm.cco_dept.dept_nm)
    val bzoffiCd: String?,       // 영업소 코드
    val bzoffiNm: String?        // 영업소명
)

// 수진자 상세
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

// 수진자 파일그룹 업데이트 응답
data class PatientFileGroupUpdateResponse(
    val patientId: String
)

// 수진자 목록
data class PatientHstListResponse(
    val patientHstId: String,       // UUID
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
    val workDtime: LocalDateTime // 생성일시
)

data class PatientDocumentStatusResponse(
    val tstReqDivCd: String?,           // 의뢰 구분 코드 (RQDV)
    val tstReqStatCd: String?,          // 의뢰 상태 코드 (RQST_S)
    val tstReqDt: String?,              // 의뢰일자
    val tstReqNo: String?,              // 의뢰번호
    val patientId: String,              // 수진자 고유 id
    val patNm: String?,                 // 수진자명
    val custCd: String?,                // 고객코드
    val custNm: String?,                // 고객명
    val directAcctCd: String?,          // 직접거래처 코드
    val directAcctNm: String?,          // 직접거래처 명
    val bzoffiCd: String?,              // 영업소 코드
    val bzoffiNm: String?,              // 영업소명
    val atchFileGrupId: String?,       // 첨부파일그룹아이디
    val reqRegYn: Boolean?,          // 의뢰서 유무
    val agmtRegYn: Boolean?,         // 동의서 유무
    val tstItemId: String? = null,      // 검사항목 아이디 (행 단위 키)
    val tstCd: String? = null,          // 검사코드
    val tstNm: String? = null,          // 검사명
    val genomeRegNo: String? = null,    // 타기관등록번호 (yyyymmdd-영업소코드-seq)
    val files: List<PatientDocumentFileDto> = emptyList()
)

/**
 * 의뢰서조회 목록의 서류 항목.
 *
 * 기존에는 `csy_atch_file` 의 (atchFileId, addInfoCd) 를 담았으나,
 * 의뢰서/동의서 보관 주체가 LIMS(S3) 로 넘어가면서 `tst_scm.rbs_tst_doc` 기준으로 바뀌었다.
 * 이미지·다운로드는 tstDocId 로 조회한다.
 */
data class PatientDocumentFileDto(
    val tstDocId: String,              // 제출서류 아이디 (rbs_tst_doc)
    val docDivCd: String,              // 서류구분코드 (TST_REQ_DOC / 10:동의서 20:의뢰서 12:통합문서)
    val docSeq: Int,                   // 동일 구분 내 연번
    val orgFileName: String?           // 표시용 원본 파일명
)

data class PatientBatchLookupResult(
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val patientId: String,
    val atchFileGrupId: String?
)

