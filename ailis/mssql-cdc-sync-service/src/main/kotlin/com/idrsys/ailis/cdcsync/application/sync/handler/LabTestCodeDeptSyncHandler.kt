package com.idrsys.ailis.cdcsync.application.sync.handler

import com.idrsys.ailis.cdcsync.adapter.persistence.PgUpsertExecutor
import com.idrsys.ailis.cdcsync.application.sync.SyncGroup
import com.idrsys.ailis.cdcsync.application.sync.TableSyncHandler
import com.idrsys.ailis.cdcsync.application.transform.MssqlTypeTransformer
import org.springframework.stereotype.Component
import java.time.LocalDateTime

/**
 * LabTestCode (MSSQL) → tst_scm.bbs_dept_tst_item (PG)
 *
 * LabTestCodeSyncHandler와 동일 토픽 구독 (fan-out)
 * MSSQL PK: TestCode (PK는 아니지만 bts_item의 tst_cd와 동일)
 * PG UNIQUE: (dept_cd, tst_cd)
 *
 * 필터: IsTestSub = true 스킵
 * PartCode → dept_cd 변환 (01~09 → 부서코드, 그 외 raw)
 * tst_dayweek: LabTestCodeSyncHandler와 동일 매핑
 * dan_div_cd: '' 고정 (schema DEFAULT 'D')
 */
@Component
class LabTestCodeDeptSyncHandler(
    private val executor: PgUpsertExecutor,
    private val transformer: MssqlTypeTransformer
) : TableSyncHandler {

    override val topic = "mssql-gcgenome.LC32_GCGENOME.dbo.LabTestCode"
    override val targetSchema = "tst_scm"
    override val targetTable = "bbs_dept_tst_item"
    override val pkColumns = listOf("dept_tst_item_id")
    override val group = SyncGroup.PRE_LAUNCH
    override val columnMapping = emptyMap<String, String>()

    override suspend fun upsert(row: Map<String, Any?>) {
        if ((row["IsTestSub"] as? Boolean) == true) return

        val deptTstItemId = (row["TestCodeID"] as? String)?.lowercase() ?: return
        val tstCd         = row["TestCode"] as? String ?: return
        val partCode      = row["PartCode"] as? String
        val scheduleDesc  = row["TestScheduleDescription"] as? String
        val now           = LocalDateTime.now()

        val mapped = mapOf(
            "dept_tst_item_id" to deptTstItemId,
            "dept_cd"          to mapDeptCd(partCode),
            "tst_cd"           to tstCd,
            "dan_div_cd"       to "",
            "tst_dayweek"      to mapDayweek(scheduleDesc),
            "tst_tatday"       to ((row["TestTATDay"] as? Number)?.toInt() ?: 0),
            "dept_tst_desc"    to "",
            "creator"          to "CDC_SYNC",
            "create_dtime"     to now,
            "updater"          to "CDC_SYNC",
            "update_dtime"     to now,
        )
        executor.upsert(
            schema               = targetSchema,
            table                = targetTable,
            pkColumns            = listOf("dept_cd", "tst_cd"),
            row                  = mapped,
            updateExcludeColumns = setOf("dept_tst_item_id", "creator", "create_dtime")
        )
    }

    override suspend fun delete(row: Map<String, Any?>) {
        val deptTstItemId = (row["TestCodeID"] as? String)?.lowercase() ?: return
        executor.delete(
            targetSchema, targetTable, pkColumns,
            mapOf("dept_tst_item_id" to deptTstItemId)
        )
    }

    private fun mapDeptCd(partCode: String?) = when (partCode) {
        "01" -> "80019805"
        "02" -> "80025502"
        "03" -> "80032470"
        "04" -> "80019805"
        "05" -> "80032045"
        "06" -> "80019821"
        "07" -> "80024752"
        "08" -> "80026674"
        "09" -> "80026702"
        else -> partCode ?: ""
    }

    private fun mapDayweek(raw: String?): String? = when (raw) {
        "금"         -> "NNNNYNN"
        "수"         -> "NNYNNNN"
        "월, 목"     -> "YNNYNNN"
        "월, 수, 금" -> "YNYNYNN"
        "월,목"      -> "YNNYNNN"
        "월-금"      -> "YYYYYNN"
        "월-목"      -> "YYYYNNN"
        "일-월"      -> "YNNNNNY"
        "화"         -> "NYNNNNN"
        "화,금"      -> "NYNNYNN"
        else         -> raw
    }
}
