package com.idrsys.ailis.ctsync.application.sync.handler

import com.idrsys.ailis.ctsync.adapter.persistence.PgUpsertExecutor

import com.idrsys.ailis.ctsync.application.sync.TableSyncHandler
import com.idrsys.ailis.ctsync.infrastructure.transform.CtTypeTransformer
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.time.LocalDateTime

@Component
class LabRegInfoSyncHandler(
    private val executor: PgUpsertExecutor,
    private val transformer: CtTypeTransformer
) : TableSyncHandler {

    override val mssqlTableName = "LabRegInfo"
    override val mssqlPkColumns = listOf("LabRegDate", "LabRegNo")
    override val targetSchema = "tst_scm"
    override val targetTable = "rbs_patient"
    override val pkColumns = listOf("patient_id")
    

    override fun mapForCopy(row: Map<String, Any?>): Map<String, Any?> {
        val rrn1 = row["PatientJuminNo01"] as? String
        val compCode = row["CompCode"] as? String
        val compSubCode = row["CompSubCode"] as? String

        return mapOf(
            "patient_id"       to row["LabRegPatientID"],
            "tst_req_dt"       to transformer.toLocalDate(row["LabRegDate"]),
            "tst_req_no"       to (row["LabRegNo"] as? Number)?.toLong(),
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
            "direct_acct_cd"   to compCode,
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
            "atch_file_grup_id" to null,
            "creator"          to (row["RegistMemberID"] as? String ?: "SYSTEM"),
            "create_dtime"     to (transformer.epochMillisToLocalDateTime(row["RegistTime"]) ?: LocalDateTime.now()),
            "updater"          to (row["EditorMemberID"] as? String ?: "SYSTEM"),
            "update_dtime"     to (transformer.epochMillisToLocalDateTime(row["EditTime"]) ?: LocalDateTime.now()),
        )
    }

    override suspend fun upsert(row: Map<String, Any?>) {
        // atch_file_grup_id는 LabRegInfoFileSyncHandler가 관리 — CT 폴링 시 null 덮어쓰기 방지
        val mapped = mapForCopy(row).toMutableMap().apply { remove("atch_file_grup_id") }

        // 같은 (tst_req_dt, tst_req_no)이지만 다른 patient_id — unique 제약조건 위반 방지
        val patientId = mapped["patient_id"]
        val tstReqDt = mapped["tst_req_dt"]
        val tstReqNo = mapped["tst_req_no"]
        if (patientId != null && tstReqDt != null && tstReqNo != null) {
            executor.deleteConflicting(
                schema = targetSchema,
                table = targetTable,
                matchClauses = mapOf("tst_req_dt" to tstReqDt, "tst_req_no" to tstReqNo),
                excludeClauses = mapOf("patient_id" to patientId)
            )
        }

        executor.upsert(targetSchema, targetTable, pkColumns, mapped)

        // 자동채번 테이블 갱신 — 뒷 4자리가 5000 이상이면 FO 채번 충돌 방지
        val tstReqNoLong = (tstReqNo as? Number)?.toLong()
        if (tstReqNoLong != null && tstReqDt != null) {
            val bzoffiCd = (tstReqNoLong / 10000).toString()
            val seq = (tstReqNoLong % 10000).toInt()
            if (seq >= 5000 && bzoffiCd.length <= 3) {
                executor.upsert(
                    schema = "tst_scm",
                    table = "rbs_req_no_mst",
                    pkColumns = listOf("target_dt", "bzoffi_cd"),
                    row = mapOf(
                        "target_dt" to tstReqDt,
                        "bzoffi_cd" to bzoffiCd,
                        "last_seq" to seq,
                        "update_dtime" to LocalDateTime.now()
                    ),
                    updateCondition = "rbs_req_no_mst.last_seq < EXCLUDED.last_seq"
                )
            }
        }

        // CT MIG로 rbs_patient 반영 후, enabled=true 기간에 stg만 저장된 레코드(tst_req_no=0)에 ASIS 채번 반영
        val directAcctBar = mapped["direct_acct_bar"] as? String
        if (directAcctBar != null && tstReqDt != null && tstReqNo != null) {
            executor.update(
                schema = "tst_scm",
                table  = "rup_api_req_stg",
                setClauses = mapOf(
                    "tst_req_dt"    to tstReqDt,
                    "tst_req_no"    to tstReqNo,
                    "regist_dtime"  to LocalDateTime.now(),
                    "update_dtime"  to LocalDateTime.now(),
                ),
                whereClauses = mapOf(
                    "cust_tst_req_no" to directAcctBar,
                    "tst_req_no"      to 0L,
                )
            )
        }

        // rbs_tst_item의 경로/구분 컬럼 동기화 (상태코드는 LabRegTest가 관리)
        if (tstReqDt != null && tstReqNo != null) {
            executor.update(
                schema = "tst_scm",
                table  = "rbs_tst_item",
                setClauses = mapOf(
                    "tst_req_path_cd" to mapped["tst_req_path_cd"],
                    "tst_req_div_cd"  to mapped["tst_req_div_cd"],
                ),
                whereClauses = mapOf(
                    "tst_req_dt" to tstReqDt,
                    "tst_req_no" to tstReqNo,
                )
            )
        }
    }

    override suspend fun delete(row: Map<String, Any?>) {
        // CT DELETE는 MSSQL PK(LabRegDate, LabRegNo)만 제공 — PG UK로 삭제
        val tstReqDt = transformer.toLocalDate(row["LabRegDate"]) ?: return
        val tstReqNo = (row["LabRegNo"] as? Number)?.toLong() ?: return
        executor.delete(targetSchema, targetTable, listOf("tst_req_dt", "tst_req_no"),
            mapOf("tst_req_dt" to tstReqDt, "tst_req_no" to tstReqNo))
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
