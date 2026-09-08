package com.idrsys.ailis.fosales.application.dto.request

data class CustInnerSearchParam(
    val custCdNm: String? = null,
    val bzoffiCd: String? = null,
    val custCds: List<String>? = null
)
