package com.idrsys.ailis.req.application.dto.response.inner

// 영업담당자 (내부 서비스용 )
data class SalesPicResponse(
    val empUserId: String,     // 영업담당자ID
    val empUserNm: String?,      // 영업담당자명
    val salsTeamCd: String,     // 영업팀코드
    val custCd: String?,         // 고객코드
    val bzMoblPhno: String? = null,  // 휴대전화번호
    val offcTelNo: String? = null,   // 사무실전화번호
)

// Page<GcgnSalsPicInfoResponse> 역직렬화용 래퍼
data class SalesPicPageResponse(
    val content: List<SalesPicResponse> = emptyList(),
)