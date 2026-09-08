package com.idrsys.ailis.ctsync.application.sync.handler

import com.idrsys.ailis.ctsync.adapter.persistence.PgLookupRepository
import com.idrsys.ailis.ctsync.adapter.persistence.PgUpsertExecutor
import com.idrsys.ailis.ctsync.application.sync.TableSyncHandler
import com.idrsys.ailis.ctsync.infrastructure.transform.CtTypeTransformer
import org.springframework.stereotype.Component
import java.time.LocalDateTime

/**
 * ProgMember (MSSQL) → base_scm.cco_user (PG)
 *
 * MSSQL PK: MemberID
 * PG PK: user_id
 *
 * 베이스라인 전용 (enabled=false). 증분 CT 폴링 사용 안 함.
 * 베이스라인 시 기존 TOBE 데이터를 _mig_cco_user_full_bak에 백업 후 TRUNCATE.
 *
 * 매핑:
 *   - AuthGroupCode: MSSQL ProgAuthGroupCode 테이블 lookup
 *   - basic_role_cd: AuthGroupCode → RO_* 매핑 + 개별 오버라이드
 *   - dept_cd: 백업 우선 → AuthGroupCode 기본 매핑
 *   - jbpo_cd: 백업 우선 → JP_TM 폴백
 *   - empl_div_cd: 백업 우선 → IsMemberEmployee 매핑
 *   - user_eng_nm: 백업 보존 (ASIS에 없음)
 *   - pswd: bcrypt 초기값 고정
 *
 * 제외: SG0800(IDR), T*(테스트), TA*(수탁), NULL
 *
 * 후행 수동 SQL: sql/cco_user_restore.sql
 *   - TOBE 전용 계정 복원 (_mig_cco_user_full_bak 기반)
 */
@Component
class ProgMemberSyncHandler(
    private val executor: PgUpsertExecutor,
    private val lookup: PgLookupRepository,
    private val transformer: CtTypeTransformer
) : TableSyncHandler {

    override val mssqlTableName = "ProgMember"
    override val mssqlPkColumns = listOf("MemberID")
    override val targetSchema = "base_scm"
    override val targetTable = "cco_user"
    override val pkColumns = listOf("user_id")

    override val baselineTruncateTables: List<Pair<String, String>> = emptyList()

    override val baselinePreCleanupSql: List<String> = listOf(
        "DROP TABLE IF EXISTS base_scm._mig_cco_user_full_bak",
        "CREATE TABLE base_scm._mig_cco_user_full_bak AS SELECT * FROM base_scm.cco_user",
        "TRUNCATE base_scm.cco_user"
    )

    companion object {
        private const val INITIAL_PSWD =
            "{bcrypt}\$2a\$10\$hgHWWdz.z/QMGAdFf6WgAOm3YYa5.O9G3MFEkxO3D5d11YM8CXtU."

        /** 제외 대상 AuthGroupCode prefix */
        private val EXCLUDED_PREFIXES = listOf("SG0800", "T", "TA")

        /** basic_role_cd 개별 오버라이드 */
        private val ROLE_OVERRIDES = mapOf(
            "219910" to "RO_BOM",
            "219916" to "RO_BOM",
            "220911" to "RO_BOM",
            "240007" to "RO_BOM",
            "250028" to "RO_BOM",
            "219919" to "RO_ERP",
            "221950" to "RO_MKP",
        )
    }

    override suspend fun upsert(row: Map<String, Any?>) {
        val memberId = row["MemberID"] as? String ?: return
        val memberName = row["MemberName"] as? String ?: return
        val memberBeginDate = transformer.toLocalDate(row["MemberBeginDate"]) ?: return

        val isActive = (row["IsMemberActive"] as? Boolean) ?: false
        val isEmployee = (row["IsMemberEmployee"] as? Boolean) ?: false

        // 1. AuthGroupCode (ProgMember 테이블에 직접 포함)
        val authGroupCode = row["AuthGroupCode"] as? String ?: return

        // 2. 제외 판단
        if (isExcluded(authGroupCode)) return

        // 3. PG lookup: 기존 백업값
        val bak = lookup.findUserBackup(memberId)

        val now = LocalDateTime.now()

        val mapped = mapOf(
            "user_id"           to memberId,
            "user_nm"           to memberName,
            "dept_cd"           to (bak?.deptCd ?: mapDeptCd(authGroupCode)),
            "emp_no"            to (row["EmployeeresNumber"] as? String),
            "lang_type_cd"      to "LG_KO",
            "natn_cd"           to "UN_KOR",
            "user_eng_nm"       to bak?.userEngNm,
            "ofpo_cd"           to null,
            "jbpo_cd"           to (bak?.jbpoCd ?: "JP_TM"),
            "email_addr"        to (row["MemberEmail"] as? String),
            "bz_mobl_phno"      to (row["MemberPhoneNo"] as? String),
            "mobl_phno"         to (row["MemberPhoneNo"] as? String),
            "offc_tel_no"       to null,
            "offc_extn_tel_no"  to null,
            "empl_div_cd"       to (bak?.emplDivCd ?: if (isEmployee) "ED_RE" else "ED_OE"),
            "user_stat"         to if (isActive) "ES_CW" else "ES_RE",
            "login_poss_yn"     to isActive,
            "pswd"              to INITIAL_PSWD,
            "pswd_chng_dtime"   to null,
            "pswd_intl_yn"      to true,
            "login_fail_num"    to 0,
            "last_login_dtime"  to null,
            "ecny_dt"           to memberBeginDate,
            "lcny_dt"           to if (!isActive) transformer.toLocalDate(row["MemberEndDate"]) else null,
            "basic_role_cd"     to resolveBasicRoleCd(memberId, authGroupCode, bak?.basicRoleCd),
            "add_role_lst"      to null,
            "remark"            to (row["MemberMemo"] as? String),
            "use_yn"            to true,
            "creator"           to "MIG",
            "create_dtime"      to now,
            "updater"           to "MIG",
            "update_dtime"      to now,
        )

        executor.upsert(
            schema = targetSchema,
            table = targetTable,
            pkColumns = pkColumns,
            row = mapped,
            updateExcludeColumns = setOf("user_id", "creator", "create_dtime")
        )
    }

    override suspend fun delete(row: Map<String, Any?>) {
        val memberId = row["MemberID"] as? String ?: return
        executor.delete(targetSchema, targetTable, pkColumns, mapOf("user_id" to memberId))
    }

    private fun isExcluded(authGroupCode: String): Boolean {
        if (authGroupCode == "SG0800") return true
        if (authGroupCode.startsWith("T")) return true
        if (authGroupCode.startsWith("TA")) return true
        return false
    }

    // ──────────────── basic_role_cd 매핑 ────────────────

    private fun resolveBasicRoleCd(memberId: String, authGroupCode: String, bakValue: String?): String {
        // 1. 개별 오버라이드
        ROLE_OVERRIDES[memberId]?.let { return it }
        // 2. 백업 값
        if (!bakValue.isNullOrBlank()) return bakValue
        // 3. AuthGroupCode 기본 매핑
        return mapBasicRoleCd(authGroupCode)
    }

    private fun mapBasicRoleCd(code: String): String = when {
        code in setOf("SG0000", "SG0100", "SG0600") -> "RO_BMP"
        code == "SG0620"                              -> "RO_BMP"
        code in setOf("SG0110", "SG0120", "SG0130")  -> "RO_TSMP"
        code in setOf("SG0140", "SG0145")             -> "RO_TSMP"
        code == "SG0150"                              -> "RO_TSMP"
        code in setOf("SG0200", "SG0220", "SG0240")  -> "RO_TSMP"
        code in setOf("SG0320", "SG0330")             -> "RO_TSMP"
        code in setOf("SG0300", "SG0340")             -> "RO_DPP"
        code == "SG0500"                              -> "RO_SLHP"
        code == "SG0520"                              -> "RO_MKP"
        code.matches(Regex("SG05[4-7]\\d"))           -> "RO_SLTP"
        code == "SG0580"                              -> "RO_SLHP"
        code == "SG0630"                              -> "RO_ERP"
        code == "SG0640"                              -> "RO_SLTP"
        code in setOf("SG0700", "SG1000")             -> "RO_SLCP"
        code == "SG9999"                              -> "RO_DPP"
        code.startsWith("SR")                         -> "RO_SLCP"
        else                                          -> "RO_TSMP"
    }

    // ──────────────── dept_cd 매핑 ────────────────

    private fun mapDeptCd(code: String): String? = when {
        code == "SG0000"                    -> "3300"
        code == "SG0100"                    -> "80019802"
        code in setOf("SG0140", "SG0145")  -> "80019822"
        code == "SG0150"                    -> "80032042"
        code == "SG0220"                    -> "80025502"
        code == "SG0500"                    -> "80008981"
        code == "SG0520"                    -> "80008987"
        code.matches(Regex("SG054\\d"))     -> "80024754"
        code.matches(Regex("SG05[57]\\d"))  -> "80026671"
        code.matches(Regex("SG056\\d"))     -> "80024755"
        code == "SG0580"                    -> "80019805"
        code == "SG0600"                    -> "80008990"
        code == "SG0620"                    -> "80008991"
        code == "SG0630"                    -> "80024756"
        code == "SG0640"                    -> "80032470"
        code == "SG9999"                    -> "80032792"
        // 1:N 분할 코드 → 상위 부서 폴백 (백업 없는 신규 유저용)
        code == "SG0120"                    -> "80019802"   // 분석팀 → 분석본부
        code == "SG0320"                    -> "80028421"   // BI팀 → AI-C팀
        code == "SG0340"                    -> "80032792"   // LIMS팀 → IS팀
        // 불명 코드 → 상위 부서 폴백
        code == "SG0110"                    -> "80019802"
        code == "SG0130"                    -> "80019802"
        code == "SG0200"                    -> "80031473"
        code == "SG0240"                    -> "80008976"
        code == "SG0300"                    -> "80032792"
        code == "SG0330"                    -> "80032045"
        code == "SG0700"                    -> "90100100"
        code == "SG1000"                    -> "90100100"
        else                                -> null
    }
}
