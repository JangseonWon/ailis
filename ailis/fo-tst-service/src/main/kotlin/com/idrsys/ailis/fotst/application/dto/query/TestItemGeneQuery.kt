package com.idrsys.ailis.fotst.application.dto.query

data class TestItemGeneSimpleInfo(
    val tstCd: String,
    val geneCd: String,
    val geneNm: String?
)

data class GeneDiseaseInfo(
    val diseaseCd: String,
    val diseaseNm: String?
)
