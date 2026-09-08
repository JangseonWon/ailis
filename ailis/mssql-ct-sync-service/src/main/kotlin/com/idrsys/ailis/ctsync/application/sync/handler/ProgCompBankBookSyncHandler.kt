package com.idrsys.ailis.ctsync.application.sync.handler

import com.idrsys.ailis.ctsync.adapter.persistence.PgUpsertExecutor
import com.idrsys.ailis.ctsync.application.sync.TableSyncHandler
import com.idrsys.ailis.ctsync.infrastructure.transform.CtTypeTransformer
import org.springframework.stereotype.Component
import java.time.LocalDateTime

/**
 * ProgCompBankBook (MSSQL) → sales_scm.sbl_colledger (PG)
 *
 * MSSQL PK: (BankBookID) UUID — PG PK와 1:1
 * PG PK: (colledger_id)
 *
 * 청구수금원장: demand(colbill_div_cd='0')와 colbill(colbill_div_cd='1')의 브릿지 테이블.
 *   BankBookID = CompDemandID (div_cd='0')
 *   BankBookID = MoneyAccountID (div_cd='1')
 *
 * baseline 순서: colledger 먼저 → demand, colbill 나중 (논리적 의존성)
 *
 * 미매핑 MSSQL 컬럼: IsBankBookLock, IsBankBookPrint,
 *   BankBookPrintPageNo, BankBookPrintLineNo, BankBookPrintTime, BankBookPrintMemberID
 */
@Component
class ProgCompBankBookSyncHandler(
    private val executor: PgUpsertExecutor,
    private val transformer: CtTypeTransformer
) : TableSyncHandler {

    override val mssqlTableName = "ProgCompBankBook"
    override val mssqlPkColumns = listOf("BankBookID")
    override val targetSchema = "sales_scm"
    override val targetTable = "sbl_colledger"
    override val pkColumns = listOf("colledger_id")

    override suspend fun upsert(row: Map<String, Any?>) {
        val colledgerId = row["BankBookID"] as? String ?: return
        val custCd      = row["CompCode"] as? String ?: return
        val colbillDt   = transformer.toLocalDate(row["BankBookDate"]) ?: return
        val colbillDivCd = (row["BankBookGubun"] as? Number)?.toInt()?.toString() ?: return
        val colbillItemNm = row["BankBookTitle"] as? String ?: return

        val now        = LocalDateTime.now()
        val registTime = transformer.epochMillisToLocalDateTime(row["RegistTime"]) ?: now
        val registId   = row["RegistMemberID"] as? String ?: "CT_SYNC"
        val editTime   = transformer.epochMillisToLocalDateTime(row["EditTime"]) ?: now
        val editId     = row["EditMemberID"] as? String ?: registId

        val mapped = mapOf(
            "colledger_id"    to colledgerId,
            "colbill_div_cd"  to colbillDivCd,
            "colbill_dt"      to colbillDt,
            "cust_cd"         to custCd,
            "colbill_item_nm" to colbillItemNm,
            "colbill_item_dtl" to (row["BankBookKind"] as? String),
            "colbill_amt"     to (transformer.toDouble(row["BankBookPrice"]) ?: 0.0),
            "colbill_memo"    to (row["BankBookNotice"] as? String),
            "creator"         to registId,
            "create_dtime"    to registTime,
            "updater"         to editId,
            "update_dtime"    to editTime,
        )
        executor.upsert(
            schema               = targetSchema,
            table                = targetTable,
            pkColumns            = pkColumns,
            row                  = mapped,
            updateExcludeColumns = setOf("creator", "create_dtime")
        )
    }

    override suspend fun delete(row: Map<String, Any?>) {
        val colledgerId = row["BankBookID"] as? String ?: return
        executor.delete(
            targetSchema, targetTable, pkColumns,
            mapOf("colledger_id" to colledgerId)
        )
    }
}
