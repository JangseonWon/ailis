package com.idrsys.ailis.fotst.adapter.persistence.mapper

import com.idrsys.ailis.fotst.application.dto.query.FoGeneSimpleInfo
import com.idrsys.ailis.fotst.application.dto.query.GeneDiseaseInfo
import com.idrsys.ailis.fotst.application.dto.query.TestItemGeneSimpleInfo
import io.r2dbc.spi.Row

internal fun Row.toTestItemGeneSimpleInfo(): TestItemGeneSimpleInfo {
    return TestItemGeneSimpleInfo(
        tstCd = this.get("tst_cd", String::class.java)!!,
        geneCd = this.get("gene_cd", String::class.java)!!,
        geneNm = this.get("gene_nm", String::class.java)
    )
}

internal fun Row.toFoGeneSimpleInfo(): FoGeneSimpleInfo = FoGeneSimpleInfo(
    geneCd = this.get("gene_cd", String::class.java)!!,
    geneNm = this.get("gene_nm", String::class.java)
)

internal fun Row.toGeneDiseaseInfo(): GeneDiseaseInfo = GeneDiseaseInfo(
    diseaseCd = this.get("disease_cd", String::class.java)!!,
    diseaseNm = this.get("disease_nm", String::class.java)
)