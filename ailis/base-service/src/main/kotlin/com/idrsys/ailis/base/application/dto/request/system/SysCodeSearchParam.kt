package com.idrsys.ailis.base.application.dto.request.system

data class SysCodeSearchParam(
    val cdNm: String? = null,
    val cd: String? = null,
    val cateCd: String? = null,
    val useYn: Boolean? = null
)