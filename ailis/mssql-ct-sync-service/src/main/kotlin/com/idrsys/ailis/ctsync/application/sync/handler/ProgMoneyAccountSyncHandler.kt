package com.idrsys.ailis.ctsync.application.sync.handler

import com.idrsys.ailis.ctsync.adapter.persistence.PgLookupRepository
import com.idrsys.ailis.ctsync.adapter.persistence.PgUpsertExecutor
import com.idrsys.ailis.ctsync.application.sync.TableSyncHandler
import com.idrsys.ailis.ctsync.infrastructure.transform.CtTypeTransformer
import org.springframework.stereotype.Component
import java.time.LocalDateTime
import java.util.UUID

/**
 * ProgMoneyAccount (MSSQL) → sales_scm.sbl_colbill + sbl_colbill_detail (PG)
 *
 * MSSQL PK: (MoneyAccountID) UUID — PG PK와 1:1
 * PG PK: (colbill_id)
 *
 * 멀티타겟: MSSQL 1건 → sbl_colbill 1건 + sbl_colbill_detail 1건
 *   TOBE에서 수금을 거래처별로 분할하기 위해 detail 테이블 정규화.
 *   baseline 시 master와 동일한 cust_cd/pay_amt로 detail 1행 생성.
 *
 * pay_method_cd: '은행'→PMMT_DP, '카드'→PMMT_CD, '현금'→PMMT_CS
 * card_comp_nm: base_scm.cco_bz_val (cate_cd='CARDINFO', item_val02=카드코드) → item_val01
 * closing_cd: 마이그 기준 항상 'CLCD_Y' — IsMoneyAccountLock 확인 후 조정 가능
 *
 * 미매핑 MSSQL 컬럼: MoneyAccountPersonName, MoneyAccountOutMoney,
 *   MoneyAccountLockTime, MoneyAccountLockMemberID, CardTradeDevision
 */
@Component
class ProgMoneyAccountSyncHandler(
    private val executor: PgUpsertExecutor,
    private val lookup: PgLookupRepository,
    private val transformer: CtTypeTransformer
) : TableSyncHandler {

    override val mssqlTableName = "ProgMoneyAccount"
    override val mssqlPkColumns = listOf("MoneyAccountID")
    override val targetSchema = "sales_scm"
    override val targetTable = "sbl_colbill"
    override val pkColumns = listOf("colbill_id")

    override val baselineTruncateTables = listOf(
        "sales_scm" to "sbl_colbill_detail",
        "sales_scm" to "sbl_colbill",
    )

    override suspend fun upsert(row: Map<String, Any?>) {
        val colbillId = row["MoneyAccountID"] as? String ?: return
        val custCd    = row["CompCode"] as? String ?: return
        val colbillDt = transformer.toLocalDate(row["MoneyAccountDate"]) ?: return

        val payMethodCd = mapPayMethodCd(row["MoneyAccountKind"] as? String) ?: return
        val cardCompCd  = row["MoneyAccountKindSub"] as? String
        val cardCompNm  = cardCompCd?.let { lookup.findCardCompNm(it) }
        val payAmt      = transformer.toDouble(row["MoneyAccountInMoney"]) ?: 0.0
        val sendYn      = transformer.toBoolean(row["IsSystemSend"]) ?: false

        val now        = LocalDateTime.now()
        val registTime = transformer.epochMillisToLocalDateTime(row["MoneyAccountRegistTime"]) ?: now
        val registId   = row["MoneyAccountRegistMemberID"] as? String ?: "CT_SYNC"
        val editTime   = transformer.epochMillisToLocalDateTime(row["EditTime"]) ?: now
        val editorId   = row["EditorMemberID"] as? String ?: registId

        // --- sbl_colbill (master) ---
        val masterRow = mapOf(
            "colbill_id"       to colbillId,
            "cust_cd"          to custCd,
            "colbill_dt"       to colbillDt,
            "pay_method_cd"    to payMethodCd,
            "card_comp_cd"     to cardCompCd,
            "card_comp_nm"     to cardCompNm,
            "pay_amt"          to payAmt,
            "card_appr_no"     to (row["CardApprovalNumber"] as? String),
            "card_no"          to (row["CardNumber"] as? String),
            "card_pay_id"      to (row["CardTradeID"] as? String),
            "card_bill_no"     to (row["CardBillNumber"] as? String),
            "instl_month"      to (row["CardMonthPayPlan"] as? String),
            "bank_deposit_id"  to (row["BankTradeID"] as? String),
            "account_year"     to (row["BankFiscalYear"] as? String),
            "surecp_slstmt_no" to (row["BankStatementNumber"] as? String),
            "sales_slstmt_no"  to (row["SystemAccountDocNumber"] as? String),
            "advrece_yn"       to false,
            "closing_cd"       to "CLCD_Y",       // 마이그 기준 항상 CLCD_Y — 추후 확인
            "send_yn"          to sendYn,
            "colledger_id"     to colbillId,
            "remark"           to (row["MoneyAccountComment"] as? String),
            "creator"          to registId,
            "create_dtime"     to registTime,
            "updater"          to editorId,
            "update_dtime"     to editTime,
        )
        executor.upsert(
            schema               = targetSchema,
            table                = targetTable,
            pkColumns            = pkColumns,
            row                  = masterRow,
            updateExcludeColumns = setOf("creator", "create_dtime")
        )

        // --- sbl_colbill_detail (TOBE 전용, 1:1 생성) ---
        val detailRow = mapOf(
            "colbill_detail_id" to UUID.randomUUID().toString(),
            "colbill_id"        to colbillId,
            "cust_cd"           to custCd,
            "pay_amt"           to payAmt,
            "remark"            to null,
            "creator"           to registId,
            "create_dtime"      to registTime,
            "updater"           to editorId,
            "update_dtime"      to editTime,
        )
        executor.upsert(
            schema               = "sales_scm",
            table                = "sbl_colbill_detail",
            pkColumns            = listOf("colbill_id", "cust_cd"),   // UK_sbl_colbill_detail
            row                  = detailRow,
            updateExcludeColumns = setOf("colbill_detail_id", "creator", "create_dtime")
        )
    }

    override suspend fun delete(row: Map<String, Any?>) {
        val colbillId = row["MoneyAccountID"] as? String ?: return
        // detail 먼저 삭제
        executor.delete(
            "sales_scm", "sbl_colbill_detail",
            listOf("colbill_id"),
            mapOf("colbill_id" to colbillId)
        )
        executor.delete(
            targetSchema, targetTable, pkColumns,
            mapOf("colbill_id" to colbillId)
        )
    }

    private fun mapPayMethodCd(kind: String?): String? = when (kind) {
        "은행" -> "PMMT_DP"
        "카드" -> "PMMT_CD"
        "현금" -> "PMMT_CS"
        else  -> null
    }
}
