package com.idrsys.ailis.fotst.application.dto.request.gene

data class TestItemGeneRegisterRequest(
    val tstCd: String,
    val geneCd: String
)

data class TestGeneRequest(
    val geneCd: String,
    val tstCd: String,
)
