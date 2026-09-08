package com.idrsys.ailis.cdcsync.application.sync.handler

import com.idrsys.ailis.cdcsync.adapter.persistence.PgLookupRepository
import com.idrsys.ailis.cdcsync.adapter.persistence.PgUpsertExecutor
import com.idrsys.ailis.cdcsync.application.sync.SyncGroup
import com.idrsys.ailis.cdcsync.application.sync.TableSyncHandler
import com.idrsys.ailis.cdcsync.application.transform.MssqlTypeTransformer
import org.springframework.stereotype.Component
import java.time.LocalDateTime

@Component
class LabRegSampleSyncHandler(
    private val executor: PgUpsertExecutor,
    private val lookup: PgLookupRepository,
    private val transformer: MssqlTypeTransformer
) : TableSyncHandler {

    override val topic = "mssql-gcgenome.LC32_GCGENOME.dbo.LabRegSample"
    override val targetSchema = "tst_scm"
    override val targetTable = "rbs_spcm"
    override val pkColumns = listOf("spcm_id")
    override val group = SyncGroup.PARALLEL_PERIOD
    override val columnMapping = emptyMap<String, String>()

    override suspend fun upsert(row: Map<String, Any?>) {
        val tstReqDt = transformer.toLocalDate(row["LabRegDate"]) ?: return
        val tstReqNo = (row["LabRegNo"] as? Number)?.toLong() ?: return
        val spcmId   = row["LabRegSampleID"] as? String ?: return

        val spcmNo   = lookup.findNextSpcmNo(tstReqDt, tstReqNo)

        val stateCode = row["SampleStateCode"] as? String ?: ""
        val spcmStatCd = if (stateCode.isNotBlank()) "SPCM_ST_$stateCode" else stateCode

        val mapped = mapOf(
            "spcm_id"        to spcmId,
            "tst_req_dt"     to tstReqDt,
            "tst_req_no"     to tstReqNo,
            "spcm_no"        to spcmNo,
            "parent_tst_req_spcm_id" to null,
            "spcm_cd"        to row["SampleCode"],
            "spcm_stat_cd"   to spcmStatCd,
            "spcm_memo"      to null,
            "spcm_take_dt"   to transformer.epochMillisToLocalDateTime(row["SampleGetTime"])?.toLocalDate(),
            "spcm_strg_dtime" to transformer.epochMillisToLocalDateTime(row["EditTime"]),
            "remove_yn"      to false,
            "rack_cd"        to null,
            "rack_posit_row" to null,
            "rack_posit_col" to null,
            "creator"        to "CDC_SYNC",
            "create_dtime"   to LocalDateTime.now(),
            "updater"        to "CDC_SYNC",
            "update_dtime"   to LocalDateTime.now(),
        )
        executor.upsert(
            schema               = targetSchema,
            table                = targetTable,
            pkColumns            = pkColumns,
            row                  = mapped,
            updateExcludeColumns = setOf("spcm_id", "spcm_no") // spcm_no 최초 할당 후 변경 금지
        )
    }

    override suspend fun delete(row: Map<String, Any?>) {
        val spcmId = row["LabRegSampleID"] as? String ?: return
        executor.delete(targetSchema, targetTable, pkColumns, mapOf("spcm_id" to spcmId))
    }
}
