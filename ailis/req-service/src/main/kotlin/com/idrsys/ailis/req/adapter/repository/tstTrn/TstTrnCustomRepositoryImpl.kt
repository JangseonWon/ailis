package com.idrsys.ailis.req.adapter.repository.tstTrn

import com.idrsys.ailis.req.application.required.repository.tstTrn.TstTrnCustomRepository
import com.idrsys.ailis.req.generated.jooq.tables.RbsTstTrn.RBS_TST_TRN
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class TstTrnCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : TstTrnCustomRepository {

    override suspend fun deleteByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Int {
        val query = dslContext.deleteFrom(RBS_TST_TRN)
            .where(RBS_TST_TRN.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_TST_TRN.TST_REQ_NO.eq(tstReqNo))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }
}
