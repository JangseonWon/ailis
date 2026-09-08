package com.idrsys.ailis.fotst.application.dto.response

import java.time.LocalDateTime

data class TestItemEssentialDocResponse(
    val itemEstlDocId: String,
    val tstCd: String,
    val docCd: String,
    val creator: String,
    val createDtime: LocalDateTime,
)

data class TestItemEssentialDocListResponse(
    val itemEstlDocId: String,
    val tstCd: String,
    val docCd: String,
    val docDivCd: String,
    val docNm: String
)

data class TestItemEssentialDocDetailResponse(
    val itemEstlDocId: String,
    val tstCd: String,
    val docCd: String,
    val docDivCd: String,
    val docNm: String,
    val docEngNm: String,
    val docFileId: String,
    val docEngFileId: String
)

data class TestItemEssentialDocFoResponse(
    val itemEstlDocId: String,
    val docCd: String,
    val docNm: String,
    val docEngNm: String?,
    val docFileId: String?,
    val docEngFileId: String?
)
