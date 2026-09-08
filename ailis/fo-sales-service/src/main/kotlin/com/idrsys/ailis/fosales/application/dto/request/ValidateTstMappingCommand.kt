package com.idrsys.ailis.fosales.application.dto.request

data class ValidateTstMappingCommand(
    val custCd: String,
    val tstCds: List<String>
)
