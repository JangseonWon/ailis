package com.idrsys.ailis.req.application.dto.response

data class RefItemListResponse(
    val refItemId: String
)

data class RefItemInnerResponse(
    val refCd: String,
    val refNm: String,
    val refCont: String
)

data class RefItemUpsertResponse(
    val inserted: Int,
    val updated: Int
)
