package com.idrsys.ailis.ctsync.adapter.persistence

import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Component
import java.time.LocalDate
import java.util.Optional

data class PatientCodes(
    val tstReqPathCd: String?,
    val tstReqDivCd: String?,
    val tstReqStatCd: String?
)

data class CustDemandInfo(
    val sapCustCd: String?,
    val billPublYn: Boolean?,
    val invcRecpEmailAddr: String?,
    val crcyCd: String?
)

@Component
class PgLookupRepository(
    @Qualifier("PG_DB_CLIENT") private val databaseClient: DatabaseClient
) {

    suspend fun findNextSpcmNo(tstReqDt: LocalDate, tstReqNo: Long): Int {
        return databaseClient.sql(
            """
            SELECT COALESCE(MAX(spcm_no), 0) + 1 AS next_no
            FROM tst_scm.rbs_spcm
            WHERE tst_req_dt = :dt AND tst_req_no = :no
            """.trimIndent()
        )
            .bind("dt", tstReqDt)
            .bind("no", tstReqNo)
            .map { row, _ -> row.get("next_no", Integer::class.java)?.toInt() ?: 1 }
            .one()
            .awaitSingleOrNull() ?: 1
    }

    suspend fun findColCd(tmplCd: String, colNm: String): String? {
        return databaseClient.sql(
            """
            SELECT col_cd FROM tst_scm.gene_tmpl_col
            WHERE tmpl_cd = :tmplCd AND col_nm = :colNm
            """.trimIndent()
        )
            .bind("tmplCd", tmplCd)
            .bind("colNm", colNm)
            .map { row, _ -> Optional.ofNullable(row.get("col_cd", String::class.java)) }
            .one()
            .awaitSingleOrNull()
            ?.orElse(null)
    }

    suspend fun findAtchGrupId(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): String? {
        return databaseClient.sql(
            """
            SELECT atch_grup_id FROM tst_scm.tbs_tst_report
            WHERE tst_req_dt = :dt AND tst_req_no = :no AND tst_cd = :tst_cd
            """.trimIndent()
        )
            .bind("dt", tstReqDt)
            .bind("no", tstReqNo)
            .bind("tst_cd", tstCd)
            .map { row, _ -> Optional.ofNullable(row.get("atch_grup_id", String::class.java)) }
            .one()
            .awaitSingleOrNull()
            ?.orElse(null)
    }

    /**
     * ProgCompCode.CompGroupCode → base_scm.cco_dept 조인하여 branch_cd(up_dept_cd), bzoffi_cd(dept_cd) 조회.
     * 100번 정도관리 부서 제외: dept_cd NOT IN ('99100100','99200100','99300100')
     * CompGroupCode가 blank이면 Pair(null, null) 반환.
     */
    suspend fun findBranchAndBzoffi(compGroupCode: String): Pair<String?, String?> =
        findBranchAndBzoffiInternal(compGroupCode, excludeQc = true)

    /**
     * progcompsubcode.CompGroupCode → base_scm.cco_dept 조인.
     * 정도관리 부서 제외 없음 (sub 프로시저 기준).
     */
    suspend fun findBranchAndBzoffiAll(compGroupCode: String): Pair<String?, String?> =
        findBranchAndBzoffiInternal(compGroupCode, excludeQc = false)

    private suspend fun findBranchAndBzoffiInternal(compGroupCode: String, excludeQc: Boolean): Pair<String?, String?> {
        if (compGroupCode.isBlank()) return Pair(null, null)
        val qcFilter = if (excludeQc) "AND dept_cd NOT IN ('99100100','99200100','99300100')" else ""
        return databaseClient.sql(
            """
            SELECT up_dept_cd, dept_cd
            FROM base_scm.cco_dept
            WHERE bzoffi_cd = :compGroupCode
              $qcFilter
            LIMIT 1
            """.trimIndent()
        )
            .bind("compGroupCode", compGroupCode)
            .map { row, _ ->
                Pair(
                    row.get("up_dept_cd", String::class.java),
                    row.get("dept_cd", String::class.java)
                )
            }
            .one()
            .awaitSingleOrNull() ?: Pair(null, null)
    }

    suspend fun findTstCdByCreator(testCodeId: String): String? {
        return databaseClient.sql(
            """
            SELECT tst_cd FROM tst_scm.bts_item
            WHERE creator = :id
            """.trimIndent()
        )
            .bind("id", testCodeId)
            .map { row, _ -> row.get("tst_cd", String::class.java) }
            .one()
            .awaitSingleOrNull()
    }

    suspend fun findTstCdByItemSubId(itemSubId: String): String? {
        return databaseClient.sql(
            """
            SELECT tst_cd FROM tst_scm.bts_item_sub
            WHERE item_sub_id = :id
            """.trimIndent()
        )
            .bind("id", itemSubId)
            .map { row, _ -> row.get("tst_cd", String::class.java) }
            .one()
            .awaitSingleOrNull()
    }

    suspend fun hasSubItems(tstCd: String): Boolean {
        return databaseClient.sql(
            """
            SELECT EXISTS (
                SELECT 1 FROM tst_scm.bts_item_sub
                WHERE tst_cd = :tstCd
            )
            """.trimIndent()
        )
            .bind("tstCd", tstCd)
            .map { row, _ -> row.get(0, Boolean::class.java) ?: false }
            .one()
            .awaitSingleOrNull() ?: false
    }

    suspend fun findCustMstId(custCd: String): String? {
        return databaseClient.sql(
            """
            SELECT cust_mst_id FROM sales_scm.scs_cust_mst
            WHERE cust_cd = :custCd
            """.trimIndent()
        )
            .bind("custCd", custCd)
            .map { row, _ -> row.get("cust_mst_id", String::class.java) }
            .one()
            .awaitSingleOrNull()
    }

    suspend fun findTstNm(tstCd: String): String? {
        return databaseClient.sql(
            """
            SELECT tst_nm FROM tst_scm.bts_item
            WHERE tst_cd = :tstCd
            """.trimIndent()
        )
            .bind("tstCd", tstCd)
            .map { row, _ -> row.get("tst_nm", String::class.java) }
            .one()
            .awaitSingleOrNull()
    }

    suspend fun findPatientAtchGrupId(tstReqDt: LocalDate, tstReqNo: Long): String? {
        return databaseClient.sql(
            """
            SELECT atch_file_grup_id FROM tst_scm.rbs_patient
            WHERE tst_req_dt = :dt AND tst_req_no = :no
            """.trimIndent()
        )
            .bind("dt", tstReqDt)
            .bind("no", tstReqNo)
            .map { row, _ -> Optional.ofNullable(row.get("atch_file_grup_id", String::class.java)) }
            .one()
            .awaitSingleOrNull()
            ?.orElse(null)
    }

    suspend fun updatePatientAtchGrupId(tstReqDt: LocalDate, tstReqNo: Long, grupId: String) {
        databaseClient.sql(
            """
            UPDATE tst_scm.rbs_patient
            SET atch_file_grup_id = :grup_id, update_dtime = now()
            WHERE tst_req_dt = :dt AND tst_req_no = :no AND atch_file_grup_id IS NULL
            """.trimIndent()
        )
            .bind("grup_id", grupId)
            .bind("dt", tstReqDt)
            .bind("no", tstReqNo)
            .fetch().rowsUpdated().awaitSingleOrNull()
    }

    suspend fun findCardCompNm(cardCompCd: String): String? {
        if (cardCompCd.isBlank()) return null
        return databaseClient.sql(
            """
            SELECT item_val01
            FROM base_scm.cco_bz_val
            WHERE cate_cd = 'CARDINFO' AND item_val02 = :cd
            LIMIT 1
            """.trimIndent()
        )
            .bind("cd", cardCompCd)
            .map { row, _ -> row.get("item_val01", String::class.java) }
            .one()
            .awaitSingleOrNull()
    }

    suspend fun findCustDemandInfo(custCd: String): CustDemandInfo? {
        return databaseClient.sql(
            """
            SELECT sap_cust_cd, bill_publ_yn, invc_recp_email_addr, crcy_cd
            FROM sales_scm.scs_cust_mst
            WHERE cust_cd = :custCd AND cust_div_cd = 'CSDV_DA'
            LIMIT 1
            """.trimIndent()
        )
            .bind("custCd", custCd)
            .map { row, _ ->
                CustDemandInfo(
                    sapCustCd = row.get("sap_cust_cd", String::class.java),
                    billPublYn = row.get("bill_publ_yn", java.lang.Boolean::class.java)?.booleanValue(),
                    invcRecpEmailAddr = row.get("invc_recp_email_addr", String::class.java),
                    crcyCd = row.get("crcy_cd", String::class.java)
                )
            }
            .one()
            .awaitSingleOrNull()
    }

    suspend fun findPatientCodes(tstReqDt: LocalDate, tstReqNo: Long): PatientCodes? {
        return databaseClient.sql(
            """
            SELECT tst_req_path_cd, tst_req_div_cd, tst_req_stat_cd
            FROM tst_scm.rbs_patient
            WHERE tst_req_dt = :dt AND tst_req_no = :no
            """.trimIndent()
        )
            .bind("dt", tstReqDt)
            .bind("no", tstReqNo)
            .map { row, _ ->
                PatientCodes(
                    tstReqPathCd = row.get("tst_req_path_cd", String::class.java),
                    tstReqDivCd  = row.get("tst_req_div_cd", String::class.java),
                    tstReqStatCd = row.get("tst_req_stat_cd", String::class.java)
                )
            }
            .one()
            .awaitSingleOrNull()
    }

    /**
     * ProgCompOrderChangeID → appr_info_no 매핑 조회.
     * ct_appr_no_map에 없으면 scs_appr_info_appr_info_no_seq에서 채번 후 INSERT.
     */
    suspend fun findOrCreateApprInfoNo(orderChangeId: String): Long {
        // 1. 기존 매핑 조회
        val existing = databaseClient.sql(
            """
            SELECT appr_info_no FROM sales_scm.ct_appr_no_map
            WHERE order_change_id = :id
            """.trimIndent()
        )
            .bind("id", orderChangeId)
            .map { row, _ -> row.get("appr_info_no", java.lang.Long::class.java)?.toLong() }
            .one()
            .awaitSingleOrNull()

        if (existing != null) return existing

        // 2. 시퀀스 채번
        val newNo = databaseClient.sql(
            "SELECT nextval('sales_scm.scs_appr_info_appr_info_no_seq') AS no"
        )
            .map { row, _ -> row.get("no", java.lang.Long::class.java)!!.toLong() }
            .one()
            .awaitSingleOrNull() ?: throw IllegalStateException("Failed to get next appr_info_no")

        // 3. 매핑 저장 (동시성 안전: ON CONFLICT 시 기존 값 반환)
        databaseClient.sql(
            """
            INSERT INTO sales_scm.ct_appr_no_map (order_change_id, appr_info_no)
            VALUES (:id, :no)
            ON CONFLICT (order_change_id) DO NOTHING
            """.trimIndent()
        )
            .bind("id", orderChangeId)
            .bind("no", newNo)
            .fetch().rowsUpdated().awaitSingleOrNull()

        // 4. 동시 INSERT 경쟁 시 기존 값 재조회
        return databaseClient.sql(
            """
            SELECT appr_info_no FROM sales_scm.ct_appr_no_map
            WHERE order_change_id = :id
            """.trimIndent()
        )
            .bind("id", orderChangeId)
            .map { row, _ -> row.get("appr_info_no", java.lang.Long::class.java)!!.toLong() }
            .one()
            .awaitSingleOrNull() ?: newNo
    }

    /**
     * 해당 appr_info_no의 다음 appr_seq 계산.
     */
    suspend fun getNextApprSeq(apprInfoNo: Long): Int {
        return databaseClient.sql(
            """
            SELECT COALESCE(MAX(appr_seq), 0) + 1 AS next_seq
            FROM sales_scm.scs_appr_info
            WHERE appr_info_no = :no
            """.trimIndent()
        )
            .bind("no", apprInfoNo)
            .map { row, _ -> row.get("next_seq", Integer::class.java)?.toInt() ?: 1 }
            .one()
            .awaitSingleOrNull() ?: 1
    }

    /**
     * 해당 appr_info_id의 기존 appr_seq 조회 (UPDATE 시 기존 seq 유지용).
     */
    suspend fun findExistingApprSeq(apprInfoId: String): Int? {
        return databaseClient.sql(
            """
            SELECT appr_seq FROM sales_scm.scs_appr_info
            WHERE appr_info_id = :id
            """.trimIndent()
        )
            .bind("id", apprInfoId)
            .map { row, _ -> row.get("appr_seq", Integer::class.java)?.toInt() }
            .one()
            .awaitSingleOrNull()
    }

    /**
     * cco_user 마이그레이션용 백업 데이터 조회.
     * _mig_cco_user_full_bak 테이블에서 기존 값을 가져온다.
     */
    suspend fun findUserBackup(userId: String): UserBackup? {
        return databaseClient.sql(
            """
            SELECT dept_cd, jbpo_cd, basic_role_cd, empl_div_cd, user_eng_nm
            FROM base_scm._mig_cco_user_full_bak
            WHERE user_id = :id
            """.trimIndent()
        )
            .bind("id", userId)
            .map { row, _ ->
                UserBackup(
                    deptCd      = row.get("dept_cd", String::class.java),
                    jbpoCd      = row.get("jbpo_cd", String::class.java),
                    basicRoleCd = row.get("basic_role_cd", String::class.java),
                    emplDivCd   = row.get("empl_div_cd", String::class.java),
                    userEngNm   = row.get("user_eng_nm", String::class.java),
                )
            }
            .one()
            .awaitSingleOrNull()
    }
}

data class UserBackup(
    val deptCd: String?,
    val jbpoCd: String?,
    val basicRoleCd: String?,
    val emplDivCd: String?,
    val userEngNm: String?,
)
