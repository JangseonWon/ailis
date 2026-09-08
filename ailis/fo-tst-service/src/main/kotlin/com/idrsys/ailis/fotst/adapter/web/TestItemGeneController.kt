package com.idrsys.ailis.fotst.adapter.web

import com.idrsys.ailis.fotst.application.dto.response.FoGeneSimpleResponse
import com.idrsys.ailis.fotst.application.dto.response.GeneDiseaseResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemGeneSimpleResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemSimpleResponse
import com.idrsys.ailis.fotst.application.usecase.TestItemGeneUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/bts/item-gene")
@Tag(name = "TestItemGeneController", description = "검사종목 유전자 Controller")
class TestItemGeneController(
    private val testItemGeneUseCase: TestItemGeneUseCase
) {

    @GetMapping("/simple")
    @Operation(summary = "getSimpleGenesByTest", description = "검사종목 유전자 simple 목록 조회 (fo-ui)")
    fun getSimpleGenesByTest(
        @RequestParam tstCd: String
    ): Flow<TestItemGeneSimpleResponse> = testItemGeneUseCase.getSimpleGenesByTest(tstCd)

    @GetMapping("/fo-genes")
    @Operation(summary = "getFoGenes", description = "유전자 목록 페이징 조회 (fo-ui 유전자 탭)")
    suspend fun getFoGenes(
        @RequestParam(required = false) keyword: String?,
        @PageableDefault(page = 0, size = 10) pageable: Pageable
    ): Page<FoGeneSimpleResponse> = testItemGeneUseCase.getFoGenes(keyword, pageable)

    @GetMapping("/fo-gene/{geneCd}/tests")
    @Operation(summary = "getTestsByGeneCd", description = "유전자별 연관 검사 목록 조회 (fo-ui 유전자 탭)")
    fun getTestsByGeneCd(
        @PathVariable geneCd: String
    ): Flow<TestItemSimpleResponse> = testItemGeneUseCase.getTestsByGeneCd(geneCd)

    @GetMapping("/fo-gene/{geneCd}/diseases")
    @Operation(summary = "getDiseasesByGeneCd", description = "유전자별 연관 질환 목록 조회 (fo-ui 유전자 탭)")
    fun getDiseasesByGeneCd(
        @PathVariable geneCd: String
    ): Flow<GeneDiseaseResponse> = testItemGeneUseCase.getDiseasesByGeneCd(geneCd)
}
