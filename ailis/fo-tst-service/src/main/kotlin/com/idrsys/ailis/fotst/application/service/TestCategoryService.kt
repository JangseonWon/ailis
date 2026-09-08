package com.idrsys.ailis.fotst.application.service

import com.idrsys.ailis.fotst.application.dto.query.TestCategoryInfo
import com.idrsys.ailis.fotst.application.dto.request.testCategory.TestCategorySearchParam
import com.idrsys.ailis.fotst.application.dto.response.TestCategoryResponse
import com.idrsys.ailis.fotst.application.required.repository.testCategory.TestCategoryCustomRepository
import com.idrsys.ailis.fotst.application.usecase.TestCategoryUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class TestCategoryService(
    private val testCategoryCustomRepository: TestCategoryCustomRepository
) : TestCategoryUseCase {

    override fun getCategories(searchParam: TestCategorySearchParam): Flow<TestCategoryResponse> =
        testCategoryCustomRepository.findCategories(searchParam).map { it.toResponse() }

    private fun TestCategoryInfo.toResponse() = TestCategoryResponse(
        tstCateId = tstCateId,
        tstLargeCateCd = tstLargeCateCd,
        tstMediumCateCd = tstMediumCateCd,
        cateNm = cateNm,
        cateAbbrNm = cateAbbrNm,
        cateEngNm = cateEngNm,
        cateEngAbbrNm = cateEngAbbrNm,
        useYn = useYn,
        sortOrder = sortOrder
    )
}
