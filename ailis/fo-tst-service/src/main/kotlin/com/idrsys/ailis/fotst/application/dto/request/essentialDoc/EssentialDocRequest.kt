package com.idrsys.ailis.fotst.application.dto.request.essentialDoc

data class TestItemEssentialDocRegisterRequest(
    val tstCd: String,
    val docCd: String
)

data class TestItemEssentialDocUpdateRequest(
    val docCd: String
)
