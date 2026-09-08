package com.idrsys.ailis.fotst.application.service

import com.idrsys.ailis.fotst.application.dto.response.FoGeneSimpleResponse
import com.idrsys.ailis.fotst.application.dto.response.GeneDiseaseResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemGeneSimpleResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemSimpleResponse
import com.idrsys.ailis.fotst.application.required.repository.testItemGene.TestItemGeneCustomRepository
import com.idrsys.ailis.fotst.application.usecase.TestItemGeneUseCase
import com.idrsys.ailis.fotst.shared.mapper.TestItemGeneMapper
import com.idrsys.ailis.fotst.shared.mapper.TestItemMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class TestItemGeneService(
    private val testItemGeneCustomRepository: TestItemGeneCustomRepository,
    private val testItemGeneMapper: TestItemGeneMapper,
    private val testItemMapper: TestItemMapper
) : TestItemGeneUseCase {

    override fun getSimpleGenesByTest(tstCd: String): Flow<TestItemGeneSimpleResponse> {
        return testItemGeneCustomRepository.findSimpleGenesByTestCd(tstCd)
            .map { testItemGeneMapper.toSimpleResponse(it) }
    }

    override suspend fun getFoGenes(keyword: String?, pageable: Pageable): Page<FoGeneSimpleResponse> {
        val total = testItemGeneCustomRepository.countFoGenes(keyword)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)
        val items = testItemGeneCustomRepository.findFoGenes(keyword, pageable)
        return PageImpl(items.map { testItemGeneMapper.toFoGeneSimpleResponse(it) }, pageable, total)
    }

    override fun getTestsByGeneCd(geneCd: String): Flow<TestItemSimpleResponse> {
        return testItemGeneCustomRepository.findTestsByGeneCd(geneCd)
            .map { testItemMapper.toSimpleResponse(it) }
    }

    override fun getDiseasesByGeneCd(geneCd: String): Flow<GeneDiseaseResponse> {
        return testItemGeneCustomRepository.findDiseasesByGeneCd(geneCd)
            .map { testItemGeneMapper.toGeneDiseaseResponse(it) }
    }
}
