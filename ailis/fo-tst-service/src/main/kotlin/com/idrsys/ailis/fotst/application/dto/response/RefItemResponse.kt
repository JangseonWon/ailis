package com.idrsys.ailis.fotst.application.dto.response

import java.time.LocalDateTime

data class TestItemRefItemResponse(
    val refItemId: String,
    val tstCd: String,
    val refCd: String,
    val estlYn: Boolean,
    val sortOrder: Int,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String?,
    val updateDtime: LocalDateTime?
)

data class TestItemRefResponse(
    val refItemId: String,
    val tstCd: String,
    val refCd: String,
    val refCateCd: String?,
    val sortOrder: Int?,
    val refNm: String,
    val refEngNm: String?,
    val estlYn: Boolean,
    val refType: String?,
    val dataFormat: String?,
    val refMinVal: Int?,
    val refMaxVal: Int?,
)

data class TestItemRefDetailResponse(
    val refItemId: String,
    val refCateCd: String,
    val tstCd: String,
    val refCd: String,
    val refNm: String,
    val refType: String,
    val refSize: Int?,
    val sortOrder: Int?,
    val estlYn: Boolean
)

data class RefItemSimple(
    val refCd: String,
    val refNm: String
)

data class TestItemRefItemsResponse(
    val tstCd: String,
    val refItems: List<RefItemSimple>
)
