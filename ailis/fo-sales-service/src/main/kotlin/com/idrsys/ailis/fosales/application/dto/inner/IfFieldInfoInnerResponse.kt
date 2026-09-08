package com.idrsys.ailis.fosales.application.dto.inner

data class IfFieldInfoInnerResponse(
    val ifFieldInfoId: String,
    val ifFieldNm: String?,
    val ifFieldColNm: String?,
    val ifFieldDesc: String?,
    val colType: String?,
    val targetPath: String?,
    val statDtlCd: String?,
    val ifFieldExps: String?,
    val colIdx: Int?
)
