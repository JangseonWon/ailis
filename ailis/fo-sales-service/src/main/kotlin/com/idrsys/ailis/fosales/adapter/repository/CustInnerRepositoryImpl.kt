package com.idrsys.ailis.fosales.adapter.repository

import com.idrsys.ailis.fosales.application.dto.inner.CustBasicInnerResponse
import com.idrsys.ailis.fosales.application.dto.inner.CustChargeInnerResponse
import com.idrsys.ailis.fosales.application.dto.inner.CustTstCdInnerResponse
import com.idrsys.ailis.fosales.application.dto.inner.CustTstCdMapping
import com.idrsys.ailis.fosales.application.dto.inner.ExcelConfigInnerResponse
import com.idrsys.ailis.fosales.application.dto.inner.IfFieldInfoInnerResponse
import com.idrsys.ailis.fosales.application.required.repository.CustInnerRepository
import com.idrsys.ailis.fosales.generated.jooq.tables.ScsCustCharge.SCS_CUST_CHARGE
import com.idrsys.ailis.fosales.generated.jooq.tables.ScsCustMst.SCS_CUST_MST
import com.idrsys.ailis.fosales.generated.jooq.tables.ScsCustReqPossTstItem.SCS_CUST_REQ_POSS_TST_ITEM
import com.idrsys.ailis.fosales.generated.jooq.tables.ScsCustTstCdMpg.SCS_CUST_TST_CD_MPG
import com.idrsys.ailis.fosales.generated.jooq.tables.ScsIfConfInfo.SCS_IF_CONF_INFO
import com.idrsys.ailis.fosales.generated.jooq.tables.ScsIfCustInfo.SCS_IF_CUST_INFO
import com.idrsys.ailis.fosales.generated.jooq.tables.ScsIfFieldInfo.SCS_IF_FIELD_INFO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitFirstOrNull
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class CustInnerRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : CustInnerRepository {

    override suspend fun findCustList(
        custCdNm: String?,
        bzoffiCd: String?,
        custCds: List<String>?
    ): List<CustBasicInnerResponse> {
        var query = dslContext
            .select(
                SCS_CUST_MST.CUST_CD,
                SCS_CUST_MST.DIRECT_ACCT_CD,
                SCS_CUST_MST.CUST_NM,
                SCS_CUST_MST.TEL_NO,
                SCS_CUST_MST.BRANCH_CD,
                SCS_CUST_MST.BZOFFI_CD
            )
            .from(SCS_CUST_MST)
            .where(SCS_CUST_MST.CUST_STAT_CD.ne("CS_CL"))

        if (!custCdNm.isNullOrBlank()) {
            query = query.and(
                SCS_CUST_MST.CUST_CD.containsIgnoreCase(custCdNm)
                    .or(SCS_CUST_MST.CUST_NM.containsIgnoreCase(custCdNm))
            )
        }
        if (!bzoffiCd.isNullOrBlank()) {
            query = query.and(SCS_CUST_MST.BZOFFI_CD.eq(bzoffiCd))
        }
        if (!custCds.isNullOrEmpty()) {
            query = query.and(SCS_CUST_MST.CUST_CD.`in`(custCds))
        }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ ->
                CustBasicInnerResponse(
                    custCd = row.get("cust_cd", String::class.java)!!,
                    directAcctCd = row.get("direct_acct_cd", String::class.java),
                    custNm = row.get("cust_nm", String::class.java)!!,
                    telNo = row.get("tel_no", String::class.java),
                    branchCd = row.get("branch_cd", String::class.java),
                    bzoffiCd = row.get("bzoffi_cd", String::class.java)
                )
            }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findTstCdByCustCdAndCustTstCd(
        custCd: String,
        custTstCd: String
    ): CustTstCdInnerResponse? {
        val query = dslContext
            .select(
                SCS_CUST_TST_CD_MPG.CUST_CD,
                SCS_CUST_TST_CD_MPG.CUST_TST_CD,
                SCS_CUST_TST_CD_MPG.TST_CD
            )
            .from(SCS_CUST_TST_CD_MPG)
            .where(
                SCS_CUST_TST_CD_MPG.CUST_CD.eq(custCd)
                    .and(SCS_CUST_TST_CD_MPG.CUST_TST_CD.eq(custTstCd))
            )

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ ->
                CustTstCdInnerResponse(
                    custCd = row.get("cust_cd", String::class.java)!!,
                    custTstCd = row.get("cust_tst_cd", String::class.java)!!,
                    tstCd = row.get("tst_cd", String::class.java)
                )
            }
            .one()
            .awaitFirstOrNull()
    }

    override suspend fun findInterfaceConfigByCustCd(custCd: String): ExcelConfigInnerResponse? {
        val query = dslContext
            .select(
                SCS_IF_CUST_INFO.HEADER_INCL_YN,
                SCS_IF_CUST_INFO.SKIP_ROW_CNT
            )
            .from(SCS_IF_CUST_INFO)
            .where(SCS_IF_CUST_INFO.CUST_CD.eq(custCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ ->
                ExcelConfigInnerResponse(
                    headerInclYn = row.get("header_incl_yn", Boolean::class.java) ?: false,
                    skipRowCnt = row.get("skip_row_cnt", Integer::class.java)?.toInt() ?: 0
                )
            }
            .one()
            .awaitFirstOrNull()
    }

    override fun findExcelFieldsByCustCd(custCd: String): Flow<IfFieldInfoInnerResponse> {
        val query = dslContext
            .select(
                SCS_IF_FIELD_INFO.IF_FIELD_INFO_ID,
                SCS_IF_FIELD_INFO.IF_FIELD_NM,
                SCS_IF_FIELD_INFO.IF_FIELD_COL_NM,
                SCS_IF_FIELD_INFO.IF_FIELD_DESC,
                SCS_IF_FIELD_INFO.COL_TYPE,
                SCS_IF_FIELD_INFO.TARGET_PATH,
                SCS_IF_FIELD_INFO.STAT_DTL_CD,
                SCS_IF_FIELD_INFO.IF_FIELD_EXPS,
                SCS_IF_CONF_INFO.COL_IDX
            )
            .from(SCS_IF_FIELD_INFO)
            .join(SCS_IF_CONF_INFO)
                .on(SCS_IF_FIELD_INFO.IF_FIELD_INFO_ID.eq(SCS_IF_CONF_INFO.IF_FIELD_INFO_ID))
            .join(SCS_IF_CUST_INFO)
                .on(SCS_IF_CUST_INFO.IF_CUST_INFO_ID.eq(SCS_IF_CONF_INFO.IF_CUST_INFO_ID))
            .where(SCS_IF_CUST_INFO.CUST_CD.eq(custCd))
            .orderBy(SCS_IF_CONF_INFO.COL_IDX.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ ->
                IfFieldInfoInnerResponse(
                    ifFieldInfoId = row.get("if_field_info_id", String::class.java)!!,
                    ifFieldNm = row.get("if_field_nm", String::class.java),
                    ifFieldColNm = row.get("if_field_col_nm", String::class.java),
                    ifFieldDesc = row.get("if_field_desc", String::class.java),
                    colType = row.get("col_type", String::class.java),
                    targetPath = row.get("target_path", String::class.java),
                    statDtlCd = row.get("stat_dtl_cd", String::class.java),
                    ifFieldExps = row.get("if_field_exps", String::class.java),
                    colIdx = row.get("col_idx", Integer::class.java)?.toInt()
                )
            }
            .all()
            .asFlow()
    }

    override suspend fun findExistingTstCdsByCustCd(
        custCd: String,
        tstCds: List<String>
    ): List<CustTstCdMapping> {
        val query = dslContext
            .select(SCS_CUST_TST_CD_MPG.CUST_TST_CD, SCS_CUST_TST_CD_MPG.TST_CD)
            .from(SCS_CUST_TST_CD_MPG)
            .where(
                SCS_CUST_TST_CD_MPG.CUST_CD.eq(custCd)
                    .and(SCS_CUST_TST_CD_MPG.CUST_TST_CD.`in`(tstCds))
            )

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ ->
                CustTstCdMapping(
                    custTstCd = row.get("cust_tst_cd", String::class.java)!!,
                    tstCd = row.get("tst_cd", String::class.java)
                )
            }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findPossTstItemsByCustCd(custCd: String): List<String> {
        val query = dslContext
            .select(SCS_CUST_REQ_POSS_TST_ITEM.TST_CD)
            .from(SCS_CUST_REQ_POSS_TST_ITEM)
            .where(SCS_CUST_REQ_POSS_TST_ITEM.CUST_CD.eq(custCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get("tst_cd", String::class.java)!! }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findCustTstCdListByTstCds(
        custCd: String,
        tstCds: List<String>
    ): List<CustTstCdInnerResponse> {
        if (tstCds.isEmpty()) return emptyList()

        val query = dslContext
            .select(
                SCS_CUST_TST_CD_MPG.CUST_CD,
                SCS_CUST_TST_CD_MPG.CUST_TST_CD,
                SCS_CUST_TST_CD_MPG.TST_CD
            )
            .from(SCS_CUST_TST_CD_MPG)
            .where(
                SCS_CUST_TST_CD_MPG.CUST_CD.eq(custCd)
                    .and(SCS_CUST_TST_CD_MPG.TST_CD.`in`(tstCds))
            )

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ ->
                CustTstCdInnerResponse(
                    custCd = row.get("cust_cd", String::class.java)!!,
                    custTstCd = row.get("cust_tst_cd", String::class.java)!!,
                    tstCd = row.get("tst_cd", String::class.java)
                )
            }
            .all()
            .asFlow()
            .toList()
    }


    override suspend fun findLabsMappings(keyword: String?): List<CustTstCdInnerResponse> {
        var condition = SCS_CUST_TST_CD_MPG.CUST_CD.eq("G010000")
        keyword?.takeIf { it.isNotBlank() }?.let {
            condition = condition.and(SCS_CUST_TST_CD_MPG.CUST_TST_NM.likeIgnoreCase("%$it%"))
        }

        val query = dslContext
            .select(
                SCS_CUST_TST_CD_MPG.CUST_CD,
                SCS_CUST_TST_CD_MPG.CUST_TST_CD,
                SCS_CUST_TST_CD_MPG.CUST_TST_NM,
                SCS_CUST_TST_CD_MPG.TST_CD
            )
            .from(SCS_CUST_TST_CD_MPG)
            .where(condition)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ ->
                CustTstCdInnerResponse(
                    custCd = row.get("cust_cd", String::class.java)!!,
                    custTstCd = row.get("cust_tst_cd", String::class.java)!!,
                    custTstNm = row.get("cust_tst_nm", String::class.java),
                    tstCd = row.get("tst_cd", String::class.java)
                )
            }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findCustChargesByConditions(
        custCds: List<String>,
        tstCds: List<String>,
        startDt: LocalDate,
        endDt: LocalDate
    ): List<CustChargeInnerResponse> {
        if (custCds.isEmpty() || tstCds.isEmpty()) return emptyList()

        val query = dslContext
            .select(
                SCS_CUST_MST.CUST_CD,
                SCS_CUST_CHARGE.TST_CD,
                SCS_CUST_CHARGE.APPLY_START_DT,
                SCS_CUST_CHARGE.APPLY_END_DT,
                SCS_CUST_CHARGE.STND_PRICE,
                SCS_CUST_CHARGE.CRCY_CD,
                SCS_CUST_CHARGE.SPECIAL_CHARGE,
                SCS_CUST_CHARGE.SUPVAL,
                SCS_CUST_CHARGE.ADDTAX,
                SCS_CUST_MST.FRGN_ACCT_YN
            )
            .from(SCS_CUST_MST)
            .leftOuterJoin(SCS_CUST_CHARGE).on(
                SCS_CUST_MST.CUST_CD.eq(SCS_CUST_CHARGE.CUST_CD)
                    .and(SCS_CUST_CHARGE.TST_CD.`in`(tstCds))
                    .and(SCS_CUST_CHARGE.APPLY_START_DT.lessOrEqual(endDt))
                    .and(SCS_CUST_CHARGE.APPLY_END_DT.greaterOrEqual(startDt))
            )
            .where(SCS_CUST_MST.CUST_CD.`in`(custCds))
            .orderBy(SCS_CUST_MST.CUST_CD.asc(), SCS_CUST_CHARGE.TST_CD.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ ->
                CustChargeInnerResponse(
                    custCd = row.get("cust_cd", String::class.java)!!,
                    tstCd = row.get("tst_cd", String::class.java),
                    applyStartDt = row.get("apply_start_dt", LocalDate::class.java),
                    applyEndDt = row.get("apply_end_dt", LocalDate::class.java),
                    stndPrice = row.get("stnd_price", java.lang.Long::class.java)?.toLong(),
                    crcyCd = row.get("crcy_cd", String::class.java),
                    specialCharge = row.get("special_charge", java.lang.Long::class.java)?.toLong(),
                    supval = row.get("supval", java.lang.Long::class.java)?.toLong(),
                    addtax = row.get("addtax", java.lang.Long::class.java)?.toLong(),
                    frgnAcctYn = row.get("frgn_acct_yn", Boolean::class.java) ?: false
                )
            }
            .all()
            .asFlow()
            .toList()
    }
}
