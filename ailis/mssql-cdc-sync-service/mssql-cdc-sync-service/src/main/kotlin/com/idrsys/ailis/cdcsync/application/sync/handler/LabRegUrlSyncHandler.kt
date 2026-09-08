package com.idrsys.ailis.cdcsync.application.sync.handler

import com.idrsys.ailis.cdcsync.adapter.persistence.PgUpsertExecutor
import com.idrsys.ailis.cdcsync.application.sync.SyncGroup
import com.idrsys.ailis.cdcsync.application.sync.TableSyncHandler
import com.idrsys.ailis.cdcsync.application.transform.MssqlTypeTransformer
import org.springframework.stereotype.Component
import java.time.LocalDateTime

/**
 * LabRegUrl (MSSQL) → tst_scm.tbs_tst_link_rst (PG)
 *
 * MSSQL PK: LabRegUrlID
 * PG UNIQUE: (tst_req_dt, tst_req_no, tst_cd, url)
 *
 * 단건 URL 설계(tbs_tst_report.rst_url)에서 다건 지원으로 확장된 테이블.
 * tbs_tst_report.rst_url 사용 안 함.
 *
 * file_nm/file_ext: LimsFilename에서 파싱 (마지막 '.' 기준)
 * file_size: MSSQL에 없음 → null
 */
@Component
class LabRegUrlSyncHandler(
    private val executor: PgUpsertExecutor,
    private val transformer: MssqlTypeTransformer
) : TableSyncHandler {

    override val topic = "mssql-gcgenome.LC32_GCGENOME.dbo.LabRegUrl"
    override val targetSchema = "tst_scm"
    override val targetTable = "tbs_tst_link_rst"
    override val pkColumns = listOf("tst_link_rst_id")
    override val group = SyncGroup.PARALLEL_PERIOD
    override val columnMapping = emptyMap<String, String>()

    override suspend fun upsert(row: Map<String, Any?>) {
        val tstLinkRstId = (row["LabRegUrlID"] as? String)?.lowercase() ?: return
        val tstReqDt     = transformer.toLocalDate(row["LabRegDate"]) ?: return
        val tstReqNo     = (row["LabRegNo"] as? Number)?.toLong() ?: return
        val tstCd        = row["ReportCode"] as? String ?: return
        val url          = row["UrlPath"] as? String ?: return

        val (fileNm, fileExt) = parseFilename(row["LimsFilename"] as? String)
        val now       = LocalDateTime.now()
        val editDtime = transformer.epochMillisToLocalDateTime(row["EditTime"]) ?: now
        val editor    = row["EditorMemberID"] as? String ?: "CDC_SYNC"

        val mapped = mapOf(
            "tst_link_rst_id" to tstLinkRstId,
            "tst_req_dt"      to tstReqDt,
            "tst_req_no"      to tstReqNo,
            "tst_cd"          to tstCd,
            "url"             to url,
            "file_nm"         to fileNm,
            "file_ext"        to fileExt,
            "file_size"       to null,
            "creator"         to editor,
            "create_dtime"    to editDtime,
            "updater"         to editor,
            "update_dtime"    to editDtime,
        )
        executor.upsert(
            schema               = targetSchema,
            table                = targetTable,
            pkColumns            = listOf("tst_req_dt", "tst_req_no", "tst_cd", "url"),
            row                  = mapped,
            updateExcludeColumns = setOf("tst_link_rst_id", "creator", "create_dtime")
        )
    }

    override suspend fun delete(row: Map<String, Any?>) {
        val tstLinkRstId = (row["LabRegUrlID"] as? String)?.lowercase() ?: return
        executor.delete(
            targetSchema, targetTable, pkColumns,
            mapOf("tst_link_rst_id" to tstLinkRstId)
        )
    }

    private fun parseFilename(limsFilename: String?): Pair<String?, String?> {
        if (limsFilename.isNullOrBlank()) return Pair(null, null)
        val dotIndex = limsFilename.lastIndexOf('.')
        return if (dotIndex > 0) {
            Pair(limsFilename.substring(0, dotIndex), limsFilename.substring(dotIndex + 1))
        } else {
            Pair(limsFilename, null)
        }
    }
}
