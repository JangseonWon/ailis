package com.idrsys.ailis.fotst.application.usecase

import com.idrsys.ailis.fotst.application.dto.response.FoGeneSimpleResponse
import com.idrsys.ailis.fotst.application.dto.response.GeneDiseaseResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemGeneSimpleResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemSimpleResponse
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface TestItemGeneUseCase {
    fun getSimpleGenesByTest(tstCd: String): Flow<TestItemGeneSimpleResponse>
    suspend fun getFoGenes(keyword: String?, pageable: Pageable): Page<FoGeneSimpleResponse>
    fun getTestsByGeneCd(geneCd: String): Flow<TestItemSimpleResponse>
    fun getDiseasesByGeneCd(geneCd: String): Flow<GeneDiseaseResponse>
}
