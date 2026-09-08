package com.idrsys.ailis.fotst.application.dto.response

import java.time.LocalDateTime

data class TestGeneResponse(
    val geneCd: String,
    val geneNm: String,
    val sortOrder: Int,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String?,
    val updateDtime: LocalDateTime?,
)

data class TestItemGeneSimpleResponse(
    val tstCd: String,
    val geneCd: String,
    val geneNm: String?,
)

data class FoGeneSimpleResponse(val geneCd: String, val geneNm: String?)

data class GeneDiseaseResponse(val diseaseCd: String, val diseaseNm: String?)
