package com.idrsys.ailis.fotst.application.dto.query

data class LimsSendRuleInfo(
    val tstCd: String,
    val useYn: Boolean,
    val requiredFields: List<LimsSendFieldInfo>
)

data class LimsSendFieldInfo(
    val fieldCd: String,
    val fieldNm: String,
    val sourceColumn: String?,
    val requiredYn: Boolean
)

data class MissingFieldInfo(
    val tstCd: String,
    val fieldCd: String,
    val fieldNm: String
)
