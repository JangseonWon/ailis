package com.idrsys.ailis.fotst.adapter.repository.rbsTstItem

import com.idrsys.ailis.fotst.application.required.repository.rbsTstItem.RbsTstItemRepository
import com.idrsys.ailis.fotst.domain.model.RbsTstItem
import com.idrsys.ailis.fotst.generated.jooq.tables.RbsTstItem.RBS_TST_ITEM
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.DSLContext
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
interface RbsTstItemDataRepository : CoroutineCrudRepository<RbsTstItem, String> {
    fun findByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): kotlinx.coroutines.flow.Flow<RbsTstItem>
}

@Repository
class RbsTstItemRepositoryImpl(
    private val rbsTstItemDataRepository: RbsTstItemDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : RbsTstItemRepository {

    override suspend fun saveAll(items: List<RbsTstItem>): List<RbsTstItem> {
        return rbsTstItemDataRepository.saveAll(items).toList()
    }

    override suspend fun deleteByRequest(tstReqDt: LocalDate, tstReqNo: Long) {
        val query = dslContext.deleteFrom(RBS_TST_ITEM)
            .where(RBS_TST_ITEM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_TST_ITEM.TST_REQ_NO.eq(tstReqNo))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }
        sql.fetch().rowsUpdated().awaitSingle()
    }

    override suspend fun findByRequest(tstReqDt: LocalDate, tstReqNo: Long): List<RbsTstItem> {
        return rbsTstItemDataRepository.findByTstReqDtAndTstReqNo(tstReqDt, tstReqNo).toList()
    }

    override suspend fun findByIds(tstItemIds: List<String>): List<RbsTstItem> {
        return rbsTstItemDataRepository.findAllById(tstItemIds).toList()
    }

    override suspend fun deleteByIds(tstItemIds: List<String>) {
        val query = dslContext.deleteFrom(RBS_TST_ITEM)
            .where(RBS_TST_ITEM.TST_ITEM_ID.`in`(tstItemIds))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }
        sql.fetch().rowsUpdated().awaitSingle()
    }
}
