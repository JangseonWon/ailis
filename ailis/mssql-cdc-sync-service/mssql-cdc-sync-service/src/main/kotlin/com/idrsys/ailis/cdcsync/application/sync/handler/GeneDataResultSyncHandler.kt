package com.idrsys.ailis.cdcsync.application.sync.handler

import com.idrsys.ailis.cdcsync.adapter.persistence.GeneDataResultRepository
import com.idrsys.ailis.cdcsync.adapter.persistence.PgLookupRepository
import com.idrsys.ailis.cdcsync.application.sync.SyncGroup
import com.idrsys.ailis.cdcsync.application.sync.TableSyncHandler
import com.idrsys.ailis.cdcsync.application.transform.MssqlTypeTransformer
import org.springframework.stereotype.Component
import java.time.LocalDateTime

/**
 * GeneDataResult (MSSQL) → tst_scm.gene_tst_rst (PG)
 *
 * MSSQL 한 행 = 하나의 유전자 컬럼 값.
 * GeneDataRowID를 gene_tst_rst_id로 사용하여 같은 GroupID 묶음을 하나의 JSONB 행으로 누적.
 *
 * rst_data 구조: {"col_cd": "값", ...}
 * - INSERT/UPDATE: || 연산자로 해당 key만 merge
 * - DELETE: - 연산자로 해당 key만 제거
 */
@Component
class GeneDataResultSyncHandler(
    private val repository: GeneDataResultRepository,
    private val lookup: PgLookupRepository,
    private val transformer: MssqlTypeTransformer
) : TableSyncHandler {

    override val topic = "mssql-gcgenome.LC32_GCGENOME.dbo.GeneDataResult"
    override val targetSchema = "tst_scm"
    override val targetTable = "gene_tst_rst"
    override val pkColumns = listOf("gene_tst_rst_id")
    override val group = SyncGroup.PARALLEL_PERIOD
    override val columnMapping = emptyMap<String, String>()

    override suspend fun upsert(row: Map<String, Any?>) {
        val rowId   = row["GeneDataRowID"] as? String ?: return
        val tstReqDt = transformer.toLocalDate(row["GeneLabRegDate"]) ?: return
        val tstReqNo = (row["GeneLabRegNo"] as? Number)?.toLong() ?: return
        val tmplCd  = row["GeneTestCode"] as? String ?: return
        val colNm   = row["GeneDataName"] as? String ?: return
        val colVal  = row["GeneDataResult01"] as? String

        val colCd = lookup.findColCd(tmplCd, colNm) ?: return  // 매핑 없으면 스킵

        repository.jsonbMergeUpsert(
            geneTstRstId = rowId,
            tstReqDt     = tstReqDt,
            tstReqNo     = tstReqNo,
            colCd        = colCd,
            colVal       = colVal,
            now          = LocalDateTime.now()
        )
    }

    override suspend fun delete(row: Map<String, Any?>) {
        val rowId  = row["GeneDataRowID"] as? String ?: return
        val tmplCd = row["GeneTestCode"] as? String ?: return
        val colNm  = row["GeneDataName"] as? String ?: return

        val colCd = lookup.findColCd(tmplCd, colNm) ?: return

        repository.removeJsonKey(rowId, colCd, LocalDateTime.now())
    }
}
