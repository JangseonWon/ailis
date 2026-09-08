package com.idrsys.ailis.req.adapter.repository.extApiLog

import com.idrsys.ailis.req.application.dto.request.extApiLog.ExtApiLogSaveCommand
import com.idrsys.ailis.req.application.required.repository.extApiLog.ExtApiLogRepository
import com.idrsys.ailis.req.generated.jooq.tables.TbsExtApiLog.TBS_EXT_API_LOG
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
class ExtApiLogRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : ExtApiLogRepository {

    override suspend fun insert(command: ExtApiLogSaveCommand) {
        val query = dslContext.insertInto(TBS_EXT_API_LOG)
            .set(TBS_EXT_API_LOG.LOG_ID, command.logId)
            .set(TBS_EXT_API_LOG.IF_TYPE, command.ifType)
            .set(TBS_EXT_API_LOG.REQ_DTIME, command.reqDtime)
            .set(TBS_EXT_API_LOG.HTTP_METHOD, command.httpMethod)
            .set(TBS_EXT_API_LOG.REQ_PATH, command.reqPath)
            .set(TBS_EXT_API_LOG.TST_REQ_DT_NO, command.tstReqDtNo)
            .set(TBS_EXT_API_LOG.TST_CD, command.tstCd)
            .set(TBS_EXT_API_LOG.REQ_BODY, command.reqBody)
            .set(TBS_EXT_API_LOG.RES_STATUS, command.resStatus)
            .set(TBS_EXT_API_LOG.RES_BODY, command.resBody)
            .set(TBS_EXT_API_LOG.DURATION_MS, command.durationMs)
            .set(TBS_EXT_API_LOG.CUST_CD, command.custCd)
            .set(TBS_EXT_API_LOG.TRACE_ID, command.traceId)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v ->
            sql = if (v != null) sql.bind(i, v) else sql.bindNull(i, String::class.java)
        }
        sql.fetch().rowsUpdated().awaitSingle()
    }
}
