package com.idrsys.ailis.fotst.adapter.web

import com.idrsys.ailis.fotst.application.dto.request.testCategory.TestCategorySearchParam
import com.idrsys.ailis.fotst.application.dto.response.TestCategoryResponse
import com.idrsys.ailis.fotst.application.usecase.TestCategoryUseCase
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springdoc.core.annotations.ParameterObject
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/bbs/tst-cate")
@Tag(name = "TestCategoryController", description = "검사 분류 조회")
class TestCategoryController(private val testCategoryUseCase: TestCategoryUseCase) {

    @GetMapping
    fun getCategories(
        @ParameterObject @Parameter(hidden = true) searchParam: TestCategorySearchParam
    ): Flow<TestCategoryResponse> = testCategoryUseCase.getCategories(searchParam)
}
