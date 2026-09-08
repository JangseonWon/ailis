package com.idrsys.ailis.ctsync.application.sync.handler

import com.idrsys.ailis.ctsync.adapter.persistence.PgUpsertExecutor
import com.idrsys.ailis.ctsync.application.sync.TableSyncHandler
import com.idrsys.ailis.ctsync.infrastructure.transform.CtTypeTransformer
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

/**
 * LabRegInfo CT 변경분 → rbs_patient_hst INSERT (이력 적재).
 * LabRegInfoSyncHandler와 동일한 mssqlTableName으로 팬아웃 등록.
 */
@Component
class LabRegInfoHstSyncHandler(
    private val executor: PgUpsertExecutor,
    private val transformer: CtTypeTransformer
) : TableSyncHandler {

    override val mssqlTableName = "LabRegInfo"
    override val mssqlPkColumns = listOf("LabRegDate", "LabRegNo")
    override val targetSchema = "tst_scm"
    override val targetTable = "rbs_patient_hst"
    override val pkColumns = listOf("patient_hst_id")
    override val baselineTruncateTables = emptyList<Pair<String, String>>()

    override suspend fun upsert(row: Map<String, Any?>) {
        val op = row["SYS_CHANGE_OPERATION"] as? String ?: "U"
        val hstCd = if (op == "I") "HST_CT_I" else "HST_CT_U"

        val rrn1 = row["PatientJuminNo01"] as? String
        val compCode = row["CompCode"] as? String
        val compSubCode = row["CompSubCode"] as? String

        val mapped = mapOf(
            "patient_hst_id"   to UUID.randomUUID().toString(),
            "hst_cd"           to hstCd,
            "hst_memo"         to "MSSQL CT 동기화",
            "worker"           to "CT_SYNC",
            "work_dtime"       to LocalDateTime.now(),
            "tst_req_dt"       to (transformer.toLocalDate(row["LabRegDate"]) ?: return),
            "tst_req_no"       to ((row["LabRegNo"] as? Number)?.toLong() ?: return),
            "use_yn"           to true,
            "tst_req_path_cd"  to mapPathCd(row["CenterCode"] as? String),
            "tst_req_div_cd"   to mapDivCd(compCode, compSubCode),
            "tst_req_stat_cd"  to mapStatCd(row["PatientTestStateCode"] as? String),
            "pat_nm"           to row["PatientName"],
            "pat_rrn1"         to rrn1,
            "pat_rrn2"         to row["PatientJuminNo02"],
            "pat_gender_cd"    to mapGenderCd(row["PatientSex"] as? String),
            "pat_bday"         to parseBirthday(rrn1),
            "pat_age"          to (row["PatientAge"] as? Number)?.toInt(),
            "pat_email"        to row["PatientEmail"],
            "direct_acct_cd"   to (compCode ?: ""),
            "direct_acct_bar"  to row["PatientSystemID"],
            "cust_cd"          to if (compSubCode.isNullOrBlank()) compCode else compSubCode,
            "hosp_chart_no"    to row["PatientChartNo"],
            "memo"             to row["PatientMemo"],
            "report_lan_cd"    to "LG_KO",
            "remark"           to row["PatientRemark"],
            "req_reg_yn"       to (transformer.toBoolean(row["IsCheckRequest"]) ?: false),
            "agmt_reg_yn"      to (transformer.toBoolean(row["IsCheckAgreement"]) ?: false),
            "medi_sbjt_nm"     to row["CompDeptName"],
            "dr_nm"            to row["PatientDoctorName"],
            "sik_room"         to row["PatientSickRoom"],
            "spcm_take_dt"     to transformer.epochMillisToLocalDateTime(row["PatientSampleGetTime"]),
            "spcm_cnt"         to (row["PatientExamCount"] as? Number)?.toInt(),
            "creator"          to (row["RegistMemberID"] as? String ?: "SYSTEM"),
            "create_dtime"     to (transformer.epochMillisToLocalDateTime(row["RegistTime"]) ?: LocalDateTime.now()),
            "updater"          to (row["EditorMemberID"] as? String ?: "SYSTEM"),
            "update_dtime"     to (transformer.epochMillisToLocalDateTime(row["EditTime"]) ?: LocalDateTime.now()),
        )
        executor.insert(targetSchema, targetTable, mapped)
    }

    override suspend fun delete(row: Map<String, Any?>) {
        val tstReqDt = transformer.toLocalDate(row["LabRegDate"]) ?: return
        val tstReqNo = (row["LabRegNo"] as? Number)?.toLong() ?: return

        val mapped = mapOf(
            "patient_hst_id"   to UUID.randomUUID().toString(),
            "hst_cd"           to "HST_CT_D",
            "hst_memo"         to "MSSQL CT 삭제",
            "worker"           to "CT_SYNC",
            "work_dtime"       to LocalDateTime.now(),
            "tst_req_dt"       to tstReqDt,
            "tst_req_no"       to tstReqNo,
            "use_yn"           to false,
            "direct_acct_cd"   to "",
            "report_lan_cd"    to "LG_KO",
            "req_reg_yn"       to false,
            "agmt_reg_yn"      to false,
            "creator"          to "CT_SYNC",
            "create_dtime"     to LocalDateTime.now(),
            "updater"          to "CT_SYNC",
            "update_dtime"     to LocalDateTime.now(),
        )
        executor.insert(targetSchema, targetTable, mapped)
    }

    private fun mapPathCd(centerCode: String?) = when (centerCode) {
        "InterfaceGCLabs", "InterfaceGCLabs2" -> "RITP_LIF"
        "InterfaceRMS"                         -> "RITP_RIF"
        "InterfaceRMSPlus"                     -> "RITP_RPIF"
        else                                   -> "RITP_AILIS"
    }

    private fun mapDivCd(compCode: String?, compSubCode: String?) = when {
        compSubCode in listOf("L0Q0001", "L0Q0002", "L0Q0007", "L0Q0008") -> "RQDV_QO"
        compCode == "Q000002" -> "RQDV_QO"
        compCode == "Q000003" -> "RQDV_TS"
        compCode == "Q000005" -> "RQDV_QI"
        compCode == "Q000006" -> "RQDV_TS"
        else                  -> "RQDV_NR"
    }

    private fun mapStatCd(code: String?) = when (code) {
        "W"  -> "RQST_W"
        "S"  -> "RQST_S"
        "I"  -> "RQST_I"
        "IC" -> "RQST_IC"
        "T"  -> "RQST_T"
        "E"  -> "RQST_E"
        "OC" -> "RQST_C"
        "M"  -> "RQST_M"
        "R"  -> "RQST_R"
        "H"  -> "RQST_H"
        "N"  -> "RQST_N"
        "F"  -> "RQST_F"
        else -> code
    }

    private fun mapGenderCd(sex: String?) = when (sex) {
        "M"  -> "GD_M"
        "F"  -> "GD_FM"
        else -> ""
    }

    private fun parseBirthday(rrn1: String?): LocalDate? {
        if (rrn1 == null || !rrn1.matches(Regex("^\\d{6}$"))) return null
        val yy = rrn1.substring(0, 2).toIntOrNull() ?: return null
        val mm = rrn1.substring(2, 4).toIntOrNull() ?: return null
        val dd = rrn1.substring(4, 6).toIntOrNull() ?: return null
        val currentYY = LocalDate.now().year % 100
        val year = if (yy > currentYY + 1) 1900 + yy else 2000 + yy
        return try { LocalDate.of(year, mm, dd) } catch (e: Exception) { null }
    }
}
