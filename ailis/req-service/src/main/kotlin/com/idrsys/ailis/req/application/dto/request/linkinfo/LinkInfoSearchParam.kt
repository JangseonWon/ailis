package com.idrsys.ailis.req.application.dto.request.linkInfo

data class LinkInfoSearchParam(
    val custCdNm: String? = null, // 고객코드/명 사용자 입력값 or 자동완성 선택시 고객코드명
    val custCd: String? = null, // 자동완성 선택시 고객코드
    val custCds: List<String> = emptyList(), // in절 조회용 고객코드 리스트
    val reqIfTypeCd: String? = null, // 연동분류 코드

)
