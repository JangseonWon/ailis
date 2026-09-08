package com.idrsys.ailis.fotst.application.required.repository.testItem

import com.idrsys.ailis.fotst.application.dto.query.TestItemFoDetailInfo
import com.idrsys.ailis.fotst.application.dto.query.TestItemSimpleInfo
import com.idrsys.ailis.fotst.application.dto.request.gene.TestGeneRequest
import com.idrsys.ailis.fotst.application.dto.request.refItem.TestItemRefRequest
import com.idrsys.ailis.fotst.application.dto.request.testItem.TestItemAutoCompleteParam
import com.idrsys.ailis.fotst.application.dto.request.testItem.TestItemSearchParam
import com.idrsys.ailis.fotst.application.dto.response.*
import com.idrsys.ailis.fotst.domain.model.StandardCharge
import com.idrsys.ailis.fotst.domain.model.TestGene
import com.idrsys.ailis.fotst.domain.model.TestItem
import com.idrsys.ailis.fotst.domain.model.TestItemSpecimen
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Pageable
import java.time.LocalDate

interface TestItemRepository {
    suspend fun findById(tstCd: String): TestItem?
    fun getItems(searchParam: TestItemSearchParam): Flow<TestItem>
    suspend fun countSimpleItems(searchParam: TestItemSearchParam, lang: String, frgnAcctYn: Boolean): Long
    suspend fun findSimpleItems(searchParam: TestItemSearchParam, pageable: Pageable = Pageable.unpaged(), lang: String, frgnAcctYn: Boolean): List<TestItemSimpleInfo>
    fun autoCompleteItems(searchParam: TestItemAutoCompleteParam): Flow<TestItemSimpleResponse>
    fun findSimpleItemByTstCd(tstCds: List<String>): Flow<TestItemSimpleResponse>
    fun findChargesByTestCd(tstCd: String): Flow<StandardCharge>
    suspend fun findLatestChargeByTestCdAndDate(tstCd: String, currentDate: LocalDate): StandardCharge?
    fun findSpecimensByTestCd(tstCd: String): Flow<TestItemSpecimen>
    fun getSpecimenDetailsByTestCd(tstCd: String): Flow<TestItemSpecimenListResponse>
    suspend fun findSpecimensByTstCds(tstCds: List<String>): Flow<TestItemSpecimensResponse>
    fun findRefItemsByTstCd(searchParam: TestItemRefRequest, lang: String): Flow<TestItemRefResponse>
    suspend fun findRefItemsByTstCds(tstCds: List<String>): Flow<TestItemRefItemsResponse>
    fun getGenes(request: TestGeneRequest): Flow<TestGene>
    fun findEssentialDocsByTstCd(tstCd: String): Flow<TestItemEssentialDocListResponse>
    fun findFoEssentialDocsByTstCd(tstCd: String): Flow<TestItemEssentialDocFoResponse>
    suspend fun findFoDetail(tstCd: String, lang: String): TestItemFoDetailInfo?
    suspend fun countSimpleItemsByTstCds(tstCds: List<String>, searchParam: TestItemSearchParam, lang: String): Long
    suspend fun findSimpleItemsByTstCds(tstCds: List<String>, searchParam: TestItemSearchParam, pageable: Pageable, lang: String): List<TestItemSimpleInfo>
}
