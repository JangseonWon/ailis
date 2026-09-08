package com.idrsys.ailis.fotst.application.usecase

import com.idrsys.ailis.fotst.application.dto.request.gene.TestGeneRequest
import com.idrsys.ailis.fotst.application.dto.request.refItem.TestItemRefRequest
import com.idrsys.ailis.fotst.application.dto.request.testItem.TestItemAutoCompleteParam
import com.idrsys.ailis.fotst.application.dto.request.testItem.TestItemSearchParam
import com.idrsys.ailis.fotst.application.dto.response.*
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface TestItemUseCase {
    suspend fun getItem(tstCd: String): TestItemResponse
    fun getItems(searchParam: TestItemSearchParam): Flow<TestItemResponse>
    suspend fun getItemsSimplePage(searchParam: TestItemSearchParam, pageable: Pageable, lang: String, frgnAcctYn: Boolean): Page<TestItemSimpleResponse>
    suspend fun getItemsSimplePageForCust(searchParam: TestItemSearchParam, pageable: Pageable, lang: String, custCd: String, frgnAcctYn: Boolean): Page<TestItemSimpleResponse>
    fun autoCompleteItems(searchParam: TestItemAutoCompleteParam): Flow<TestItemSimpleResponse>
    suspend fun getCurrentStandardChargeByTest(tstCd: String): StandardChargeResponse?
    fun getChargesByTest(tstCd: String): Flow<StandardChargeResponse>
    fun getSpecimensByTest(tstCd: String): Flow<TestItemSpecimenListResponse>
    fun getRefItemsByTstCd(searchParam: TestItemRefRequest, lang: String): Flow<TestItemRefResponse>
    fun getGenes(request: TestGeneRequest): Flow<TestGeneResponse>
    fun getEssentialDocsByTest(tstCd: String): Flow<TestItemEssentialDocListResponse>
    fun getFoEssentialDocsByTest(tstCd: String): Flow<TestItemEssentialDocFoResponse>
    suspend fun getTestItemDetail(tstCd: String, lang: String): TestItemDetailResponse
    suspend fun getLabsSimplePage(searchParam: TestItemSearchParam, pageable: Pageable, lang: String): Page<TestItemSimpleResponse>
}
