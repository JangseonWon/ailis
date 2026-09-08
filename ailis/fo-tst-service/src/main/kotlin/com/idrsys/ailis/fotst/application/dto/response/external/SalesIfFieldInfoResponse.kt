package com.idrsys.ailis.fotst.application.dto.response.external

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "sales-service에서 가져온 고객별 엑셀 필드 정보 응답")
data class SalesIfFieldInfoResponse(
    val ifFieldInfoId: String,
    val ifFieldNm: String,
    val ifFieldColNm: String?,
    val ifFieldDesc: String?,
    val colType: String?,
    val targetPath: String?,
    val statDtlCd: String?,
    val ifFieldExps: String?,
    val colIdx: Int?
)
