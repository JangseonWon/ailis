package com.idrsys.ailis.ctsync.application.sync.handler

import com.idrsys.ailis.ctsync.adapter.persistence.PgLookupRepository
import com.idrsys.ailis.ctsync.adapter.persistence.PgUpsertExecutor
import com.idrsys.ailis.ctsync.application.sync.TableSyncHandler
import com.idrsys.ailis.ctsync.infrastructure.transform.CtTypeTransformer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Component
import java.time.LocalDateTime

/**
 * ProgCompOrderChangeApprovalLog (MSSQL) → sales_scm.scs_appr_info (PG)
 *
 * MSSQL PK: (ProgCompOrderChangeApprovalLogID)
 * PG PK: (appr_info_id)
 * PG UK: (appr_info_no, appr_seq)
 *
 * appr_info_no: ProgCompOrderChangeID 그룹별로 ct_appr_no_map 매핑 테이블을 통해
 *               scs_appr_info_appr_info_no_seq 시퀀스 채번.
 * appr_seq: 동일 appr_info_no 내 MAX(appr_seq)+1 순번.
 *           기존 행(UPDATE) 시 기존 seq 유지.
 * appr_doc_type_cd: MSSQL ProgCompOrderChange.OrderChangeKind 기준
 *                   취소(CCRS_50계열) → APDC_CN, 시검(그 외) → APDC_ET
 * appr_stat_cd: 'APST_C' (결재완료 — 과거 확정 이력)
 */
@Component
class ProgCompOrderChangeApprovalLogSyncHandler(
    private val executor: PgUpsertExecutor,
    private val lookup: PgLookupRepository,
    private val transformer: CtTypeTransformer,
    @Qualifier("MSSQL_JDBC") private val mssqlJdbc: JdbcTemplate
) : TableSyncHandler {

    override val mssqlTableName = "ProgCompOrderChangeApprovalLog"
    override val mssqlPkColumns = listOf("ProgCompOrderChangeApprovalLogID")
    override val targetSchema = "sales_scm"
    override val targetTable = "scs_appr_info"
    override val pkColumns = listOf("appr_info_id")

    override val baselineTruncateTables: List<Pair<String, String>> = emptyList()

    override val baselinePreCleanupSql: List<String> = listOf(
        "TRUNCATE sales_scm.scs_appr_info",
        "TRUNCATE sales_scm.ct_appr_no_map"
    )

    /** 취소 사유 코드 (CCRS_50 계열 → APDC_CN) */
    private val cancelKinds = setOf(
        "005", "05",
        "A01", "A02", "A03", "A05", "A06", "A07", "A10", "A11", "A13", "A16",
        "B03", "B04", "B05", "B10", "B11", "B16", "B17"
    )

    override suspend fun upsert(row: Map<String, Any?>) {
        val apprInfoId     = row["ProgCompOrderChangeApprovalLogID"] as? String ?: return
        val orderChangeId  = row["ProgCompOrderChangeID"] as? String ?: return
        val memberIdRaw    = row["ApprovaledMemberID"] as? String ?: return
        val memberId       = memberIdRaw.trim()
        val approvalTime   = transformer.toLocalDateTime(row["ApprovalTime"])

        val now = LocalDateTime.now()

        // 1. MSSQL에서 OrderChangeKind 조회 → appr_doc_type_cd 결정
        val apprDocTypeCd = resolveApprDocTypeCd(orderChangeId)

        // 2. ProgCompOrderChangeID → appr_info_no 매핑 (조회 or 채번)
        val apprInfoNo = lookup.findOrCreateApprInfoNo(orderChangeId)

        // 3. appr_seq 결정: 기존 행이면 기존 seq 유지, 신규면 다음 seq
        val existingSeq = lookup.findExistingApprSeq(apprInfoId)
        val apprSeq = existingSeq ?: lookup.getNextApprSeq(apprInfoNo)

        val mapped = mapOf(
            "appr_info_id"       to apprInfoId,
            "appr_info_no"       to apprInfoNo,
            "appr_seq"           to apprSeq,
            "appr_doc_type_cd"   to apprDocTypeCd,
            "appr_person_emp_no" to memberId,
            "appr_stat_cd"       to "APST_C",
            "appr_cmpl_dtime"    to approvalTime,
            "appr_memo"          to null,
            "creator"            to "CT_SYNC",
            "create_dtime"       to now,
            "updater"            to "CT_SYNC",
            "update_dtime"       to now,
        )

        executor.upsert(
            schema               = targetSchema,
            table                = targetTable,
            pkColumns            = listOf("appr_info_id"),
            row                  = mapped,
            updateExcludeColumns = setOf("appr_info_id", "creator", "create_dtime")
        )
    }

    override suspend fun delete(row: Map<String, Any?>) {
        val apprInfoId = row["ProgCompOrderChangeApprovalLogID"] as? String ?: return

        executor.delete(
            targetSchema, targetTable,
            listOf("appr_info_id"),
            mapOf("appr_info_id" to apprInfoId)
        )
    }

    /**
     * MSSQL ProgCompOrderChange.OrderChangeKind 조회 → APDC 코드 결정.
     * 취소(cancelKinds) → APDC_CN, 시검 → APDC_ET, 조회 실패(삭제된 건 등) → APDC_ET
     */
    private suspend fun resolveApprDocTypeCd(orderChangeId: String): String {
        val orderChangeKind = withContext(Dispatchers.IO) {
            mssqlJdbc.query(
                "SELECT OrderChangeKind FROM dbo.ProgCompOrderChange WHERE ProgCompOrderChangeID = ?",
                { rs, _ -> rs.getString("OrderChangeKind") },
                orderChangeId
            ).firstOrNull()
        }
        return if (orderChangeKind in cancelKinds) "APDC_CN" else "APDC_ET"
    }
}
