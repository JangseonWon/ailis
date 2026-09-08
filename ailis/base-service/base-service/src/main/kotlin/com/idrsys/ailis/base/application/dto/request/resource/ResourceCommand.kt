package com.idrsys.ailis.base.application.dto.request

data class ResourceCreateCommand(
    val resourceNm: String,
    val resourceTypeCd: String,
    val path: String,
    val depth: Int,
    val selector: String?,
    val method: String?,
    val authCd: String,
)
data class ResourceUpdateCommand(
    val resourceNm: String,
    val resourceTypeCd: String,
    val path: String,
    val depth: Int,
    val selector: String?,
    val method: String?,
    val authCd: String,
    val useYn: Boolean
)
