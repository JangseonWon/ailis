package com.idrsys.ailis.fotst.application.required.repository.testItemGene

import com.idrsys.ailis.fotst.application.dto.query.FoGeneSimpleInfo
import com.idrsys.ailis.fotst.application.dto.query.GeneDiseaseInfo
import com.idrsys.ailis.fotst.application.dto.query.TestItemGeneSimpleInfo
import com.idrsys.ailis.fotst.application.dto.query.TestItemSimpleInfo
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Pageable

interface TestItemGeneCustomRepository {
    fun findSimpleGenesByTestCd(tstCd: String): Flow<TestItemGeneSimpleInfo>
    suspend fun countFoGenes(keyword: String?): Long
    suspend fun findFoGenes(keyword: String?, pageable: Pageable): List<FoGeneSimpleInfo>
    fun findTestsByGeneCd(geneCd: String): Flow<TestItemSimpleInfo>
    fun findDiseasesByGeneCd(geneCd: String): Flow<GeneDiseaseInfo>
}
