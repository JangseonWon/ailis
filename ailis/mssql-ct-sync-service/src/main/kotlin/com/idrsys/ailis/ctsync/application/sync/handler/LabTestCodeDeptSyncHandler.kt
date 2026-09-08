package com.idrsys.ailis.ctsync.application.sync.handler

import com.idrsys.ailis.ctsync.adapter.persistence.PgUpsertExecutor

import com.idrsys.ailis.ctsync.application.sync.TableSyncHandler
import com.idrsys.ailis.ctsync.infrastructure.transform.CtTypeTransformer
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
    private val transformer: CtTypeTransformer
) : TableSyncHandler {

    override val mssqlTableName = "LabTestCode"
    override val mssqlPkColumns = listOf("TestCode")
    override val targetSchema = "tst_scm"
    override val targetTable = "bbs_dept_tst_item"
    override val pkColumns = listOf("dept_tst_item_id")
    

    override suspend fun upsert(row: Map<String, Any?>) {
        if ((row["IsTestSub"] as? Boolean) == true) return

        val deptTstItemId = (row["TestCodeID"] as? String) ?: return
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
            "creator"          to "CT_SYNC",
            "create_dtime"     to now,
            "updater"          to "CT_SYNC",
            "update_dtime"     to now,
        )
        // PartCode 변경 시 같은 PK(dept_tst_item_id)에 다른 dept_cd가 들어와
        // ON CONFLICT (dept_cd, tst_cd) 미매치 → PK 중복 에러 방지
        executor.deleteConflicting(
            schema = targetSchema,
            table = targetTable,
            matchClauses = mapOf("dept_tst_item_id" to deptTstItemId),
            excludeClauses = mapOf("dept_cd" to mapDeptCd(partCode))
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
        // CT DELETE는 MSSQL PK(TestCode)만 제공 → tst_cd로 해당 검사코드의 부서 전부 삭제
        val tstCd = row["TestCode"] as? String ?: return
        executor.delete(targetSchema, targetTable, listOf("tst_cd"),
            mapOf("tst_cd" to tstCd))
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
