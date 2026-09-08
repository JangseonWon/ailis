package com.idrsys.ailis.fotst.application.dto.request.refItem

data class TestItemRefItemRegisterRequest(
    val tstCd: String,
    val refCd: String,
    val estlYn: Boolean,
    val sortOrder: Int
)

data class TestItemRefItemUpdateRequest(
    val estlYn: Boolean,
    val sortOrder: Int
)

data class TestItemRefRequest(
    val refCateCd: String?,
    val tstCd: String
)
