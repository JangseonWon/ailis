package com.idrsys.ailis.fotst.application.required.repository.testCategory

import com.idrsys.ailis.fotst.application.dto.query.TestCategoryInfo
import com.idrsys.ailis.fotst.application.dto.request.testCategory.TestCategorySearchParam
import kotlinx.coroutines.flow.Flow

interface TestCategoryCustomRepository {
    fun findCategories(searchParam: TestCategorySearchParam): Flow<TestCategoryInfo>
}
