package com.idrsys.ailis.fotst.adapter.repository.rbsRefItem

import com.idrsys.ailis.fotst.application.required.repository.rbsRefItem.RbsRefItemRepository
import com.idrsys.ailis.fotst.domain.model.RbsRefItem
import com.idrsys.ailis.fotst.generated.jooq.tables.RbsRefItem.RBS_REF_ITEM
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.DSLContext
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
interface RbsRefItemDataRepository : CoroutineCrudRepository<RbsRefItem, String> {
    fun findByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): kotlinx.coroutines.flow.Flow<RbsRefItem>
}

@Repository
class RbsRefItemRepositoryImpl(
    private val rbsRefItemDataRepository: RbsRefItemDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : RbsRefItemRepository {

    override suspend fun saveAll(refItems: List<RbsRefItem>): List<RbsRefItem> {
        return rbsRefItemDataRepository.saveAll(refItems).toList()
    }

    override suspend fun deleteByRequest(tstReqDt: LocalDate, tstReqNo: Long) {
        val query = dslContext.deleteFrom(RBS_REF_ITEM)
            .where(RBS_REF_ITEM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_REF_ITEM.TST_REQ_NO.eq(tstReqNo))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }
        sql.fetch().rowsUpdated().awaitSingle()
    }

    override suspend fun findByRequest(tstReqDt: LocalDate, tstReqNo: Long): List<RbsRefItem> {
        return rbsRefItemDataRepository.findByTstReqDtAndTstReqNo(tstReqDt, tstReqNo).toList()
    }
}
