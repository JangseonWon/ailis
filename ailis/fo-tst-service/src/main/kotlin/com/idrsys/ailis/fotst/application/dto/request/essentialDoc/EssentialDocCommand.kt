package com.idrsys.ailis.fotst.application.dto.request.essentialDoc

data class TestItemEssentialDocCreateCommand(
    val tstCd: String,
    val docCd: String
)

data class TestItemEssentialDocUpdateCommand(
    val docCd: String
)
