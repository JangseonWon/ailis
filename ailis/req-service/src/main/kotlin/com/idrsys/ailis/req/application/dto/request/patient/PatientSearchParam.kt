package com.idrsys.ailis.req.application.dto.request.patient

data class PatientSearchParam(
    val startTstReqDt: String? = null,  // 의뢰일자 시작
    val endTstReqDt: String? = null,    // 의뢰일자 종료
    val startTstReqNo: Long? = null,     // 의뢰번호 시작
    val endTstReqNo: Long? = null,       // 의뢰번호 종료
    val deptCd: String? = null,         // 영업소 코드
    /* 검사의뢰 등록 : 고객 입력값
    검사의뢰 조회 : 재수탁거래처 입력값
     */
    val custCdNm: String? = null,       // 고객코드/명 사용자 입력값 or 자동완성 선택시 고객코드명
    val custCd: String? = null,         // 자동완성 선택시 고객코드
    val custCds: List<String> = emptyList(), // 고객코드명 like 검색 join 용 in 절
    /**/
    val patNm: String? = null,           // 수진자명 like
    /**/
    val directAcctCdNm: String? = null,  // 직접거래처 사용자 입력값
    val directAcctCd: String? = null,    // 자동완성 선택시 직접거래처코드
    val directAcctCds: List<String?> = emptyList(), // 직접거래처 like 검색 join 용 in 절
    /**/
    val hospChartNo: String? = null,     // 차트번호 like
    /**/
    val creatorNm: String? = null,    // 등록자 사용자 입력값
    val creator: String? = null,         // 등록자
    val creators: List<String> = emptyList(), // 등록자 like 검색 join 용 in 절
    /**/
    val salsTeamCd: String? = null,       // 영업팀 - selectbox 선택값
    /**/
    val empUserId: String? = null,        // 영업담당자 - selectbox 선택값
    val empUserIdNm: String? = null,        // 영업담당자
    val empUserIds: List<String> = emptyList(), // 영업담당자 like 검색 join 용 in 절
    /**/
    val useYn: Boolean? = null,           // 사용여부
)

data class PatientHstSearchParam(
    val useYn: Boolean? = false,        // 사용여부
    val startTstReqDt: String? = null,  // 의뢰일자 시작
    val endTstReqDt: String? = null,    // 의뢰일자 종료
    val startTstReqNo: Long? = null,    // 의뢰번호 시작
    val endTstReqNo: Long? = null,      // 의뢰번호 종료
    val startWorkDt: String? = null,    // 삭제일자 시작
    val endWorkDt: String? = null,      // 삭제일자 종료
)

data class PatientDocumentSearchParam (
    val startTstReqDt: String? = null,          // 의뢰 일자 시작
    val endTstReqDt: String? = null,            // 의뢰 일자 종료
    val startTstReqNo: Long? = null,            // 의뢰 번호 시작
    val endTstReqNo: Long? = null,              // 의뢰 번호 종료
    val reqRegYn: Boolean? = null,              // 의뢰서 도착 여부
    val agmtRegYn: Boolean? = null,             // 동의서 도착 여부
    val patNm: String? = null,                  // 수진자명 (부분일치)
    val tstCd: String? = null,                  // 검사코드 (자동완성 선택값)
    val custCds: List<String> = emptyList(),    // 고객코드 IN 절 필터링 (RO_SLCP 역할 기반)
)