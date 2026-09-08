package com.idrsys.ailis.fosales.adapter.repository

import com.idrsys.ailis.fosales.application.dto.inner.HpLoginUserAuthInfoResponse
import com.idrsys.ailis.fosales.application.required.repository.HpLoginUserInnerRepository
import com.idrsys.ailis.fosales.generated.jooq.tables.ScsCustMst.SCS_CUST_MST
import com.idrsys.ailis.fosales.generated.jooq.tables.ScsHpLoginUser.SCS_HP_LOGIN_USER
import kotlinx.coroutines.reactive.awaitFirstOrNull
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
class HpLoginUserInnerRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : HpLoginUserInnerRepository {

    override suspend fun findAuthInfoByUsername(username: String): HpLoginUserAuthInfoResponse? {
        val query = dslContext
            .select(
                SCS_HP_LOGIN_USER.LOGIN_ID,
                SCS_HP_LOGIN_USER.CUST_CD,
                SCS_CUST_MST.CUST_NM,
                SCS_HP_LOGIN_USER.LOGIN_NM,
                SCS_HP_LOGIN_USER.LOGIN_PSWD,
                SCS_HP_LOGIN_USER.LOGIN_FAIL_NUM,
                SCS_HP_LOGIN_USER.USE_YN,
                SCS_CUST_MST.FRGN_ACCT_YN,
                SCS_CUST_MST.NATN_CD,
                SCS_CUST_MST.USE_LANG_CD,
                SCS_CUST_MST.CRCY_CD,
                SCS_CUST_MST.SPCM_PICKUP_METHOD_CD,
                SCS_CUST_MST.REQ_POSS_TST_LIMIT_YN,
                SCS_CUST_MST.EXCEL_REQ_PROC_CD,
            )
            .from(SCS_HP_LOGIN_USER)
            .leftJoin(SCS_CUST_MST).on(SCS_HP_LOGIN_USER.CUST_CD.eq(SCS_CUST_MST.CUST_CD))
            .where(SCS_HP_LOGIN_USER.LOGIN_ID.eq(username))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ ->
                HpLoginUserAuthInfoResponse(
                    userId = row.get("login_id", String::class.java)!!,
                    custCd = row.get("cust_cd", String::class.java)!!,
                    custNm = row.get("cust_nm", String::class.java) ?: "",
                    loginNm = row.get("login_nm", String::class.java) ?: "",
                    passwd = row.get("login_pswd", String::class.java)!!,
                    loginFailNum = row.get("login_fail_num", Integer::class.java)?.toInt() ?: 0,
                    enabled = row.get("use_yn", Boolean::class.java) ?: true,
                    frgnAcctYn = row.get("frgn_acct_yn", Boolean::class.java) ?: false,
                    natnCd = row.get("natn_cd", String::class.java) ?: "",
                    useLangCd = row.get("use_lang_cd", String::class.java) ?: "",
                    crcyCd = row.get("crcy_cd", String::class.java) ?: "",
                    spcmPickupMethodCd = row.get("spcm_pickup_method_cd", String::class.java) ?: "",
                    reqPossTstLimitYn = row.get("req_poss_tst_limit_yn", Boolean::class.java) ?: false,
                    excelReqProcCd = row.get("excel_req_proc_cd", String::class.java) ?: "ERPC_RV",
                )
            }
            .one()
            .awaitFirstOrNull()
    }
}
