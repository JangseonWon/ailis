package com.idrsys.ailis.ctsync.application.sync.handler

import com.idrsys.ailis.ctsync.adapter.persistence.GeneDataResultRepository
import com.idrsys.ailis.ctsync.adapter.persistence.PgLookupRepository

import com.idrsys.ailis.ctsync.application.sync.TableSyncHandler
import com.idrsys.ailis.ctsync.infrastructure.transform.CtTypeTransformer
import org.springframework.stereotype.Component
import java.time.LocalDateTime

/**
 * GeneDataResult (MSSQL) → tst_scm.gene_tst_rst (PG)
 *
 * MSSQL PK: (LabRegDate, LabRegNo, OrderCode, TestCode, GeneDataRowID, GeneDataTemplateID, GeneDataID)
 * PG PK: gene_tst_rst_id (= GeneDataRowID)
 *
 * MSSQL 한 행 = 하나의 유전자 컬럼 값.
 * GeneDataRowID를 gene_tst_rst_id로 사용하여 같은 RowID 묶음을 하나의 JSONB 행으로 누적.
 *
 * 컬럼 매핑:
 *   GeneDataTemplateID → tmpl_cd
 *   GeneDataID → col_nm → gene_tmpl_col JOIN → col_cd
 *   TestCode → tst_cd
 *   GeneDataRowSeq → row_seq (non-PK, upsert only)
 *
 * rst_data 구조: {"col_cd": "값", ...}
 * - INSERT/UPDATE: || 연산자로 해당 key만 merge
 * - DELETE: - 연산자로 해당 key만 제거
 */
@Component
class GeneDataResultSyncHandler(
    private val repository: GeneDataResultRepository,
    private val lookup: PgLookupRepository,
    private val transformer: CtTypeTransformer
) : TableSyncHandler {

    override val mssqlTableName = "GeneDataResult"
    override val mssqlPkColumns = listOf(
        "LabRegDate", "LabRegNo", "OrderCode", "TestCode",
        "GeneDataRowID", "GeneDataTemplateID", "GeneDataID"
    )
    override val targetSchema = "tst_scm"
    override val targetTable = "gene_tst_rst"
    override val pkColumns = listOf("gene_tst_rst_id")


    override suspend fun upsert(row: Map<String, Any?>) {
        val rowId    = row["GeneDataRowID"] as? String ?: return
        val tstReqDt = transformer.toLocalDate(row["LabRegDate"]) ?: return
        val tstReqNo = (row["LabRegNo"] as? Number)?.toLong() ?: return
        val tstCd    = row["TestCode"] as? String ?: return
        val tmplCd   = row["GeneDataTemplateID"] as? String ?: return
        val colNm    = row["GeneDataID"] as? String ?: return
        val rowSeq   = (row["GeneDataRowSeq"] as? Number)?.toInt() ?: 0
        val colVal   = row["GeneDataResult01"] as? String

        val colCd = lookup.findColCd(tmplCd, colNm) ?: return  // 매핑 없으면 스킵

        repository.jsonbMergeUpsert(
            geneTstRstId = rowId,
            tstReqDt     = tstReqDt,
            tstReqNo     = tstReqNo,
            tstCd        = tstCd,
            tmplCd       = tmplCd,
            rowSeq       = rowSeq,
            colCd        = colCd,
            colVal       = colVal,
            now          = LocalDateTime.now()
        )
    }

    override suspend fun delete(row: Map<String, Any?>) {
        val rowId  = row["GeneDataRowID"] as? String ?: return
        val tmplCd = row["GeneDataTemplateID"] as? String ?: return
        val colNm  = row["GeneDataID"] as? String ?: return

        val colCd = lookup.findColCd(tmplCd, colNm) ?: return

        repository.removeJsonKey(rowId, colCd, LocalDateTime.now())
    }
}
