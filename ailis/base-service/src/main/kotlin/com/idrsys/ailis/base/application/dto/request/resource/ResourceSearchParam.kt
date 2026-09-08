package com.idrsys.ailis.base.application.dto.request.resource

data class ResourceSearchParam(
    val q: String? = null,
    val path: String? = null,
    val resourceNm: String? = null,
    val authCd: String? = null
)