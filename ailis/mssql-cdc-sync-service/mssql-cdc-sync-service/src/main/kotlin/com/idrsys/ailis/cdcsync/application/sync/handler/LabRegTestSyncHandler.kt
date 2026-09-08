package com.idrsys.ailis.cdcsync.application.sync.handler

import com.idrsys.ailis.cdcsync.adapter.persistence.PgUpsertExecutor
import com.idrsys.ailis.cdcsync.application.sync.SyncGroup
import com.idrsys.ailis.cdcsync.application.sync.TableSyncHandler
import com.idrsys.ailis.cdcsync.application.transform.MssqlTypeTransformer
import org.springframework.stereotype.Component

@Component
class LabRegTestSyncHandler(
    private val executor: PgUpsertExecutor,
    private val transformer: MssqlTypeTransformer
) : TableSyncHandler {

    override val topic = "mssql-gcgenome.LC32_GCGENOME.dbo.LabRegTest"
    override val targetSchema = "tst_scm"
    override val targetTable = "rbs_tst_item"
    override val pkColumns = emptyList<String>()
    override val group = SyncGroup.PARALLEL_PERIOD
    override val columnMapping = emptyMap<String, String>()

    override suspend fun upsert(row: Map<String, Any?>) {
        val tstReqDt  = transformer.toLocalDate(row["LabRegDate"]) ?: return
        val tstReqNo  = (row["LabRegNo"] as? Number)?.toLong() ?: return
        val tstCd     = row["OrderCode"] as? String ?: return
        val limsLatDt = transformer.epochMillisToLocalDateTime(row["DueDate"])?.toLocalDate()

        executor.update(
            schema      = targetSchema,
            table       = targetTable,
            setClauses  = mapOf("lims_tat_dt" to limsLatDt),
            whereClauses = mapOf(
                "tst_req_dt" to tstReqDt,
                "tst_req_no" to tstReqNo,
                "tst_cd"     to tstCd
            )
        )
    }

    override suspend fun delete(row: Map<String, Any?>) {
        val tstReqDt = transformer.toLocalDate(row["LabRegDate"]) ?: return
        val tstReqNo = (row["LabRegNo"] as? Number)?.toLong() ?: return
        val tstCd    = row["OrderCode"] as? String ?: return

        executor.update(
            schema      = targetSchema,
            table       = targetTable,
            setClauses  = mapOf("lims_tat_dt" to null),
            whereClauses = mapOf(
                "tst_req_dt" to tstReqDt,
                "tst_req_no" to tstReqNo,
                "tst_cd"     to tstCd
            )
        )
    }
}
