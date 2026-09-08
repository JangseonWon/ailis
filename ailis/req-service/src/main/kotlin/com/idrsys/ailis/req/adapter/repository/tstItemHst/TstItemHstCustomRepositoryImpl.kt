package com.idrsys.ailis.req.adapter.repository.tstItemHst

import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemHstCustomRepository
import com.idrsys.ailis.req.generated.jooq.tables.RbsTstItemHst.RBS_TST_ITEM_HST
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class TstItemHstCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : TstItemHstCustomRepository {

    override suspend fun deleteByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Int {
        val query = dslContext.deleteFrom(RBS_TST_ITEM_HST)
            .where(RBS_TST_ITEM_HST.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_TST_ITEM_HST.TST_REQ_NO.eq(tstReqNo))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }
}
