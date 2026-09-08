package com.idrsys.ailis.ctsync.application.sync.handler

import com.idrsys.ailis.ctsync.adapter.persistence.PgLookupRepository
import com.idrsys.ailis.ctsync.adapter.persistence.PgUpsertExecutor
import com.idrsys.ailis.ctsync.application.sync.TableSyncHandler
import com.idrsys.ailis.ctsync.infrastructure.transform.CtTypeTransformer
import org.springframework.stereotype.Component
import java.time.LocalDateTime

/**
 * ProgCompDemand (MSSQL) → sales_scm.sbl_demand (PG)
 *
 * MSSQL PK: (CompDemandDate, CompCode)
 * PG PK: (demand_id) — CompDemandID UUID
 *
 * 파생 컬럼:
 *   supval = SumCompDemandPrice - SumCompDemandAdditionalTax
 *   dscnt_rate = (1 - demandCharge/stndPrice) * 100, 음수는 0 처리
 *
 * PG lookup (scs_cust_mst WHERE cust_div_cd='CSDV_DA'):
 *   sap_cust_cd, bill_publ_yn, invc_recp_email_addr, curr_cd(=crcy_cd)
 *
 * 미매핑 MSSQL 컬럼: SumAdditivePrice, IsCompDemandSync
 */
@Component
class ProgCompDemandSyncHandler(
    private val executor: PgUpsertExecutor,
    private val lookup: PgLookupRepository,
    private val transformer: CtTypeTransformer
) : TableSyncHandler {

    override val mssqlTableName = "ProgCompDemand"
    override val mssqlPkColumns = listOf("CompDemandDate", "CompCode")
    override val targetSchema = "sales_scm"
    override val targetTable = "sbl_demand"
    override val pkColumns = listOf("demand_id")

    override suspend fun upsert(row: Map<String, Any?>) {
        val demandId     = row["CompDemandID"] as? String ?: return
        val custCd       = row["CompCode"] as? String ?: return
        val demandDt     = transformer.toLocalDate(row["CompDemandDate"]) ?: return
        val demandStartDt = transformer.toLocalDate(row["CompDemandBeginDate"]) ?: return
        val demandEndDt  = transformer.toLocalDate(row["CompDemandEndDate"]) ?: return

        val stndPrice    = transformer.toDouble(row["SumOrderDefaultPrice"]) ?: 0.0
        val demandCharge = transformer.toDouble(row["SumCompDemandPrice"]) ?: 0.0
        val addtax       = transformer.toDouble(row["SumCompDemandAdditionalTax"]) ?: 0.0
        val insurePrice  = transformer.toDouble(row["SumInsurePrice"]) ?: 0.0

        val supval = demandCharge - addtax
        val dscntRate = when {
            demandCharge == 0.0 && stndPrice == 0.0 -> 0.0
            stndPrice == 0.0                        -> 0.0   // 음수 → 0 처리
            demandCharge == 0.0                     -> 100.0
            else -> ((1 - (demandCharge / stndPrice)) * 100).coerceAtLeast(0.0)
        }

        val custInfo = lookup.findCustDemandInfo(custCd)
        val now = LocalDateTime.now()
        val compDemandTime     = transformer.epochMillisToLocalDateTime(row["CompDemandTime"]) ?: now
        val compDemandMemberId = row["CompDemandMemberID"] as? String ?: "CT_SYNC"

        val mapped = mapOf(
            "demand_id"              to demandId,
            "demand_dt"              to demandDt,
            "cust_cd"                to custCd,
            "demand_start_dt"        to demandStartDt,
            "demand_end_dt"          to demandEndDt,
            "stnd_price"             to stndPrice,
            "supval"                 to supval,
            "demand_charge"          to demandCharge,
            "addtax"                 to addtax,
            "dscnt_rate"             to dscntRate,
            "demand_create_dtime"    to compDemandTime,
            "demand_creator_emp_no"  to compDemandMemberId,
            "insure_price"           to insurePrice,
            "invc_output_dtime"      to transformer.epochMillisToLocalDateTime(row["CompDemandPrintTime"]),
            "invc_output_empno"      to (row["CompDemandPrintMemberID"] as? String),
            "slstmt_no"              to (row["SalesStatementCode"] as? String),
            "slstmt_send_dt"         to transformer.epochMillisToLocalDateTime(row["SalesStatementEditTime"])?.toLocalDate(),
            "slstmt_send_emp_no"     to (row["SalesStatementMemberID"] as? String),
            "demand_memo"            to (row["CompDemandMemo"] as? String),
            "sap_cust_cd"            to custInfo?.sapCustCd,
            "bill_publ_yn"           to (custInfo?.billPublYn ?: false),
            "invc_recp_email_addr"   to custInfo?.invcRecpEmailAddr,
            "colledger_id"           to demandId,
            "curr_cd"                to custInfo?.crcyCd,
            "fx_demand_charge"       to 0.0,
            "demand_type"            to "10",
            "creator"                to compDemandMemberId,
            "create_dtime"           to compDemandTime,
            "updater"                to compDemandMemberId,
            "update_dtime"           to compDemandTime,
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
        // CT DELETE 시 MSSQL PK(CompDemandDate, CompCode)만 제공 — CompDemandID 없음
        val demandDt = transformer.toLocalDate(row["CompDemandDate"]) ?: return
        val custCd   = row["CompCode"] as? String ?: return
        executor.delete(
            targetSchema, targetTable,
            listOf("demand_dt", "cust_cd"),
            mapOf("demand_dt" to demandDt, "cust_cd" to custCd)
        )
    }
}
