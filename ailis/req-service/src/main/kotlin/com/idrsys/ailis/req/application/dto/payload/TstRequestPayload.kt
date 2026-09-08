package com.idrsys.ailis.req.application.dto.payload

data class TstRequestPayload(
    val custCd: String?,
    val patNm: String?,
    val patRrn1: String?,
    val patGenderCd: String?,
    val patAge: Int?,
    val hospChartNo: String?,
    val mediSbjtNm: String?,
    val drNm: String?,
    val sikRoom: String?,
    val memo: String?,
    val tstItems: List<TstItemPayload>,
    val refItems: List<RefItemPayload>
)

data class TstItemPayload(
    val tstCd: String,
    val spcmCd: String
)

data class RefItemPayload(
    val refCd: String,
    val refCont: String
)
