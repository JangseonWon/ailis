package com.idrsys.ailis.req.application.dto.response.external

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "sales-service에서 가져온 고객별 엑셀 필드 정보 응답")
data class SalesIfFieldInfoResponse(
    val ifFieldInfoId: String,
    val ifFieldNm: String,
    val ifFieldColNm: String?,
    val ifFieldDesc: String?,
    val colType: String?,           // CT_DIRECT, CT_REF, CT_TST
    val targetPath: String?,        // patNm, refItems[].refCd:refCont 등
    val statDtlCd: String?,         // TA0001 등 (CT_REF용)
    val ifFieldExps: String?,       // M→GD_M,F→GD_FM 등 (값 변환식)
    val colIdx: Int?                // 엑셀 컬럼 인덱스 (1=A)
)
