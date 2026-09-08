package com.idrsys.ailis.fotst.application.usecase

import com.idrsys.ailis.fotst.application.dto.request.testCategory.TestCategorySearchParam
import com.idrsys.ailis.fotst.application.dto.response.TestCategoryResponse
import kotlinx.coroutines.flow.Flow

interface TestCategoryUseCase {
    fun getCategories(searchParam: TestCategorySearchParam): Flow<TestCategoryResponse>
}
