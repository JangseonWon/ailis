package com.idrsys.ailis.ctsync.application.sync.handler

import com.idrsys.ailis.ctsync.adapter.persistence.PgLookupRepository
import com.idrsys.ailis.ctsync.adapter.persistence.PgUpsertExecutor
import com.idrsys.ailis.ctsync.application.sync.TableSyncHandler
import com.idrsys.ailis.ctsync.infrastructure.transform.CtTypeTransformer
import org.springframework.stereotype.Component
import java.time.LocalDateTime
import java.util.UUID

/**
 * LabRegOrder CT 변경분 → rbs_tst_item_hst INSERT (이력 적재).
 * LabRegOrderSyncHandler와 동일한 mssqlTableName으로 팬아웃 등록.
 */
@Component
class LabRegOrderHstSyncHandler(
    private val executor: PgUpsertExecutor,
    private val lookup: PgLookupRepository,
    private val transformer: CtTypeTransformer
) : TableSyncHandler {

    override val mssqlTableName = "LabRegOrder"
    override val mssqlPkColumns = listOf("LabRegDate", "LabRegNo", "OrderCode")
    override val targetSchema = "tst_scm"
    override val targetTable = "rbs_tst_item_hst"
    override val pkColumns = listOf("tst_item_hst_id")
    override val baselineTruncateTables = emptyList<Pair<String, String>>()

    override suspend fun upsert(row: Map<String, Any?>) {
        val op = row["SYS_CHANGE_OPERATION"] as? String ?: "U"
        val hstCd = if (op == "I") "HST_CT_I" else "HST_CT_U"

        val tstReqDt = transformer.toLocalDate(row["LabRegDate"]) ?: return
        val tstReqNo = (row["LabRegNo"] as? Number)?.toLong() ?: return

        val patientCodes    = lookup.findPatientCodes(tstReqDt, tstReqNo)
        val compDemandPrice = transformer.toDouble(row["CompDemandPrice"]) ?: 0.0
        val additionalTax   = transformer.toDouble(row["AdditionalTax"]) ?: 0.0

        val mapped = mapOf(
            "tst_item_hst_id"           to UUID.randomUUID().toString(),
            "hst_cd"                    to hstCd,
            "hst_memo"                  to "MSSQL CT 동기화",
            "worker"                    to "CT_SYNC",
            "work_dtime"                to LocalDateTime.now(),
            "tst_req_dt"                to tstReqDt,
            "tst_req_no"                to tstReqNo,
            "tst_cd"                    to (row["OrderCode"] as? String ?: return),
            "tst_req_path_cd"           to patientCodes?.tstReqPathCd,
            "tst_req_div_cd"            to patientCodes?.tstReqDivCd,
            "spcm_cd"                   to row["SampleCode"],
            "emer_yn"                   to false,
            "retst_num"                 to 0,
            "tst_stat1_cd"              to "",
            "tst_stat2_cd"              to "",
            "tst_rst_type_id"           to "",
            "exrt_price"                to 0.0,
            "insure_price"              to (transformer.toDouble(row["OrderInsurePrice"]) ?: 0.0),
            "stnd_price"                to (transformer.toDouble(row["OrderDefaultPrice"]) ?: 0.0),
            "crcy_cd"                   to "CRCY_KRW",
            "demand_charge"             to compDemandPrice,
            "supval"                    to (compDemandPrice - additionalTax),
            "addtax"                    to additionalTax,
            "demand_price_update_yn"    to (transformer.toBoolean(row["IsCompDemandPriceChange"]) ?: false),
            "demand_price_update_dtime" to null,
            "closing_cd"                to if (transformer.toBoolean(row["IsCompDemand"]) == true) "CLCD_Y" else "CLCD_N",
            "closing_dtime"             to transformer.toLocalDate(row["CompDemandDate"])?.atStartOfDay(),
            "exrt_id"                   to null,
            "closing_demand_charge"     to compDemandPrice,
            "closing_supval"            to (compDemandPrice - additionalTax),
            "closing_addtax"            to additionalTax,
            "charge_change_cd"          to row["OrderChangeKind"],
            "closing_memo"              to row["DemandMemo"],
            "closing_user"              to row["CompDemandMemberID"],
            "lims_apply_cd"             to "",
            "creator"                   to (row["RegistMemberID"] as? String ?: "SYSTEM"),
            "create_dtime"              to (transformer.epochMillisToLocalDateTime(row["RegistTime"]) ?: LocalDateTime.now()),
            "updater"                   to (row["EditorMemberID"] as? String ?: "SYSTEM"),
            "update_dtime"              to (transformer.epochMillisToLocalDateTime(row["EditTime"]) ?: LocalDateTime.now()),
        )
        executor.insert(targetSchema, targetTable, mapped)
    }

    override suspend fun delete(row: Map<String, Any?>) {
        val tstReqDt = transformer.toLocalDate(row["LabRegDate"]) ?: return
        val tstReqNo = (row["LabRegNo"] as? Number)?.toLong() ?: return
        val tstCd = row["OrderCode"] as? String ?: return

        val mapped = mapOf(
            "tst_item_hst_id"           to UUID.randomUUID().toString(),
            "hst_cd"                    to "HST_CT_D",
            "hst_memo"                  to "MSSQL CT 삭제",
            "worker"                    to "CT_SYNC",
            "work_dtime"                to LocalDateTime.now(),
            "tst_req_dt"                to tstReqDt,
            "tst_req_no"                to tstReqNo,
            "tst_cd"                    to tstCd,
            "emer_yn"                   to false,
            "retst_num"                 to 0,
            "tst_stat1_cd"              to "",
            "tst_stat2_cd"              to "",
            "tst_rst_type_id"           to "",
            "insure_price"              to 0.0,
            "stnd_price"                to 0.0,
            "crcy_cd"                   to "CRCY_KRW",
            "demand_charge"             to 0.0,
            "supval"                    to 0.0,
            "addtax"                    to 0.0,
            "demand_price_update_yn"    to false,
            "lims_apply_cd"             to "",
            "creator"                   to "CT_SYNC",
            "create_dtime"              to LocalDateTime.now(),
            "updater"                   to "CT_SYNC",
            "update_dtime"              to LocalDateTime.now(),
        )
        executor.insert(targetSchema, targetTable, mapped)
    }
}
