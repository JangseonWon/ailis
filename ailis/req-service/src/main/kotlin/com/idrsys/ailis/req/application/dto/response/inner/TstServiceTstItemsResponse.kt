package com.idrsys.ailis.req.application.dto.response.inner

// 검사항목 (내부 서비스용 )
data class TstServiceTstItemsResponse(
    val tstCd: String,              // 검사코드
    val tstNm: String,              // 검사명
)

data class TestItemSpecimensResponse(
    val tstCd: String,
    val specimens: List<SpecimenSimple>
)

data class SpecimenSimple(
    val spcmCd: String,
    val spcmNm: String?
)