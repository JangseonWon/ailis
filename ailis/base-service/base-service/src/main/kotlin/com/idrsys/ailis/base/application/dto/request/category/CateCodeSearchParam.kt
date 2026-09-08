package com.idrsys.ailis.base.application.dto.request.category

data class CateCodeSearchParam (
    val cateNm: String? = null,
    val cateCd: String? = null,
    val useYn: Boolean? = null,
    val bizType: String? = null,
)