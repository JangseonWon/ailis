package com.idrsys.ailis.req.application.dto.request.tstItem

data class TstItemSearchParam(
    val startTstReqDt: String? = null,  // 의뢰일자 시작
    val endTstReqDt: String? = null,    // 의뢰일자 종료
    val startCreateDt: String? = null,  // 등록일자 시작
    val endCreateDt: String? = null,    // 등록일자 종료
    val startTstReqNo: Long? = null,     // 의뢰번호 시작
    val endTstReqNo: Long? = null,       // 의뢰번호 종료

    val tstReqDt: String? = null,        // 의뢰일자 (정확히 일치)
    val tstReqNo: Long? = null,          // 의뢰번호 (정확히 일치)

    val custCdNm: String? = null,       // 고객코드/명 사용자 입력값 or 자동완성 선택시 고객코드명
    val custCd: String? = null,         // 자동완성 선택시 고객코드
    val custCds: List<String> = emptyList(), // 고객코드명 like 검색 join 용 in 절

    val directAcctCdNm: String? = null,  // 직접거래처 사용자 입력값
    val directAcctCd: String? = null,    // 자동완성 선택시 직접거래처코드
    val directAcctCds: List<String?> = emptyList(), // 직접거래처 like 검색 join 용 in 절

    val apprStep: String? = null,       // 승인상태

    /**/
    val creatorNm: String? = null,       // 등록자ID/명 사용자 입력값 or 자동완성 선택시 등록자명
    val creator: String? = null,         // 자동완성 선택시 등록자 ID
    val creators: List<String> = emptyList(), // 등록자 like 검색 join 용 in 절
    val patNm: String? = null,           // 수진자명 like
    val hospChartNo: String? = null,     // 차트번호 like
    /**/
    val deptCd: String? = null,         // 영업소 코드 (bzoffiCd) - service layer에서 custCds로 변환
    val deptCds: List<String> = emptyList(), // 영업소 코드 멀티셀렉
    val empUserId: String? = null,       // 영업담당자 - 자동완성 선택값
    val empUserIdNm: String? = null,     // 영업담당자 - like 검색 입력값
    val empUserIds: List<String> = emptyList(), // 영업담당자 like 검색 join 용 in 절
    val salsTeamCd: String? = null,      // 영업팀
    /**/
    val reqDivCd: String? = null,        // 구분
    val chargeChangeCd: String? = null,   // 사유코드
    val tstDeptCd: String? = null,        // 검사부서 코드
    val wrklstCds: List<String> = emptyList(), // 워크리스트 코드 (멀티셀렉)
    val tstCd: String? = null,            // 검사코드 (자동완성 선택값)
    val tstCds: List<String> = emptyList(), // 검사코드 (멀티셀렉)
    val genomeRegNo: String? = null,      // 타기관등록번호
)
