package com.idrsys.ailis.req.application.dto.response.inner

// 참조항목 validation 정보 (내부 서비스용)
data class TstServiceRefItemsResponse(
    val refCd: String,
    val refType: String,
    val dataFormat: String,
    val refSize: Int,
    val rangeChkYn: Boolean,
    val refMinVal: Int,
    val refMaxVal: Int
)