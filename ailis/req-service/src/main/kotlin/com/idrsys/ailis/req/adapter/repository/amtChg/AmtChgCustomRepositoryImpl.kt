package com.idrsys.ailis.req.adapter.repository.amtChg

import com.idrsys.ailis.req.adapter.persistence.mapper.toAmtChgInfo
import com.idrsys.ailis.req.application.dto.query.AmtChgInfo
import com.idrsys.ailis.req.application.dto.request.amtChg.AmtChgSearchParam
import com.idrsys.ailis.req.application.required.repository.amtChg.AmtChgCustomRepository
import com.idrsys.ailis.req.domain.enums.ApprovalStatus
import com.idrsys.ailis.req.generated.jooq.tables.BbsDeptTstItem.BBS_DEPT_TST_ITEM
import com.idrsys.ailis.req.generated.jooq.tables.BtsItem.BTS_ITEM
import com.idrsys.ailis.req.generated.jooq.tables.BtsStndCharge.BTS_STND_CHARGE
import com.idrsys.ailis.req.generated.jooq.tables.RbsAmtChg.RBS_AMT_CHG
import com.idrsys.ailis.req.generated.jooq.tables.RbsPatient.RBS_PATIENT
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.Query
import org.jooq.Record
import org.jooq.SelectLimitStep
import org.jooq.impl.DSL
import org.springframework.data.domain.Pageable
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class AmtChgCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : AmtChgCustomRepository {

    override suspend fun findAmtChgList(
        searchParam: AmtChgSearchParam,
        pageable: Pageable,
        userId: String?,
        myApprovalInfoNos: List<Long>?
    ): List<AmtChgInfo> {
        val conditions = buildConditions(searchParam, userId, myApprovalInfoNos)

        val bsc = BTS_STND_CHARGE.`as`("bsc")

        val lateralSubquery = DSL.lateral(
            DSL.select(
                BTS_STND_CHARGE.STND_PRICE,
                BTS_STND_CHARGE.SUPVAL,
                BTS_STND_CHARGE.ADDTAX
            )
                .from(BTS_STND_CHARGE)
                .where(
                    BTS_STND_CHARGE.TST_CD.eq(RBS_AMT_CHG.TST_CD)
                        .and(BTS_STND_CHARGE.APPLY_START_DT.le(RBS_AMT_CHG.TST_REQ_DT))
                        .and(BTS_STND_CHARGE.APPLY_END_DT.ge(RBS_AMT_CHG.TST_REQ_DT))
                )
                .orderBy(BTS_STND_CHARGE.APPLY_START_DT.desc())
                .limit(1)
        ).`as`("bsc")

        val query = dslContext.select(
            RBS_AMT_CHG.AMT_CHG_ID,
            RBS_AMT_CHG.TST_REQ_DT,
            RBS_AMT_CHG.TST_REQ_NO,
            RBS_AMT_CHG.TST_CD,
            RBS_AMT_CHG.BEFORE_CHANGE_PRICE,
            RBS_AMT_CHG.AFTER_CHANGE_PRICE,
            RBS_AMT_CHG.PRICE_CHANGE_CD,
            RBS_AMT_CHG.TST_ITEM_SET_YN,
            RBS_AMT_CHG.APPR_INFO_NO,
            RBS_AMT_CHG.APPR_SUBMS_EMP_NO,
            RBS_AMT_CHG.APPR_SUBMS_DTIME,
            RBS_AMT_CHG.CURR_APPR_SEQ,
            RBS_AMT_CHG.LAST_APPR_STAT_CD,
            RBS_AMT_CHG.APPR_LVL_CD,
            RBS_AMT_CHG.OLD_TST_REQ_DT,
            RBS_AMT_CHG.OLD_TST_REQ_NO,
            RBS_AMT_CHG.REMARK,
            RBS_AMT_CHG.CREATOR,
            RBS_AMT_CHG.CREATE_DTIME,
            RBS_AMT_CHG.UPDATER,
            RBS_AMT_CHG.UPDATE_DTIME,
            RBS_PATIENT.CUST_CD,
            RBS_PATIENT.DIRECT_ACCT_CD,
            RBS_PATIENT.PAT_NM,
            BTS_ITEM.TST_NM,
            DSL.field("bsc.stnd_price", java.math.BigDecimal::class.java).`as`("stnd_price"),
            DSL.field("bsc.supval", java.math.BigDecimal::class.java).`as`("supval"),
            DSL.field("bsc.addtax", java.math.BigDecimal::class.java).`as`("addtax")
        )
            .from(RBS_AMT_CHG)
            .innerJoin(RBS_PATIENT).on(
                RBS_AMT_CHG.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_AMT_CHG.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .leftOuterJoin(BTS_ITEM).on(
                RBS_AMT_CHG.TST_CD.eq(BTS_ITEM.TST_CD)
                    .and(RBS_AMT_CHG.TST_REQ_DT.between(BTS_ITEM.START_DT, BTS_ITEM.END_DT))
            )
            .leftOuterJoin(lateralSubquery).on(DSL.trueCondition())
            .where(conditions)
            .orderBy(
                RBS_AMT_CHG.CREATE_DTIME.desc(),
                RBS_AMT_CHG.TST_REQ_DT.desc(),
                RBS_AMT_CHG.TST_REQ_NO.desc(),
                RBS_AMT_CHG.TST_CD.asc()
            )
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toAmtChgInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun countAmtChgs(
        searchParam: AmtChgSearchParam,
        userId: String?,
        myApprovalInfoNos: List<Long>?
    ): Long {
        val conditions = buildConditions(searchParam, userId, myApprovalInfoNos)

        val query = dslContext.selectCount()
            .from(RBS_AMT_CHG)
            .innerJoin(RBS_PATIENT).on(
                RBS_AMT_CHG.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_AMT_CHG.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .where(conditions)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, java.lang.Long::class.java)!!.toLong() }
            .one()
            .awaitSingle()
    }

    override suspend fun findTstNmByTstCd(tstCd: String): String? {
        val query = dslContext.select(BTS_ITEM.TST_NM)
            .from(BTS_ITEM)
            .where(BTS_ITEM.TST_CD.eq(tstCd))
            .orderBy(BTS_ITEM.START_DT.desc())
            .limit(1)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get("tst_nm", String::class.java) }
            .first()
            .awaitSingleOrNull()
    }

    private fun buildConditions(
        searchParam: AmtChgSearchParam,
        userId: String? = null,
        myApprovalInfoNos: List<Long>? = null
    ): List<Condition> {
        val conds = mutableListOf<Condition>()

        // 내 결재 필터 (myApproval = true일 때)
        if (searchParam.myApproval && userId != null) {
            val myApprovalConditions = mutableListOf<Condition>()
            // 내가 등록한 것
            myApprovalConditions += RBS_AMT_CHG.CREATOR.eq(userId)
            // 내가 결재 라인에 있는 것 (현재 결재 차례이거나 이미 승인한 것)
            if (!myApprovalInfoNos.isNullOrEmpty()) {
                myApprovalConditions += RBS_AMT_CHG.APPR_INFO_NO.`in`(myApprovalInfoNos)
            }
            conds += DSL.or(myApprovalConditions)
        }

        // 의뢰일자 범위
        searchParam.startReqDt?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_AMT_CHG.TST_REQ_DT.ge(LocalDate.parse(it))
        }
        searchParam.endReqDt?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_AMT_CHG.TST_REQ_DT.le(LocalDate.parse(it))
        }

        // 등록일자 범위
        searchParam.startCreateDt?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_AMT_CHG.CREATE_DTIME.ge(LocalDate.parse(it).atStartOfDay())
        }
        searchParam.endCreateDt?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_AMT_CHG.CREATE_DTIME.le(LocalDate.parse(it).atTime(23, 59, 59, 999999999))
        }

        // 의뢰번호 범위
        val startReqNo = searchParam.startReqNo
        val endReqNo = searchParam.endReqNo
        if (startReqNo != null && endReqNo != null) {
            conds += RBS_AMT_CHG.TST_REQ_NO.ge(startReqNo)
            conds += RBS_AMT_CHG.TST_REQ_NO.le(endReqNo)
        } else if (startReqNo != null) {
            conds += RBS_AMT_CHG.TST_REQ_NO.eq(startReqNo)
        } else if (endReqNo != null) {
            conds += RBS_AMT_CHG.TST_REQ_NO.le(endReqNo)
        }

        // 직접거래처코드
        searchParam.directAcctCd?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_PATIENT.DIRECT_ACCT_CD.eq(it)
        }
        if (searchParam.directCds.isNotEmpty()) {
            conds += RBS_PATIENT.DIRECT_ACCT_CD.`in`(searchParam.directCds)
        }

        // 재수탁거래처코드
        searchParam.custCd?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_PATIENT.CUST_CD.eq(it)
        }
        if (searchParam.custCds.isNotEmpty()) {
            conds += RBS_PATIENT.CUST_CD.`in`(searchParam.custCds)
        }

        // 등록자
        searchParam.creator?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_AMT_CHG.CREATOR.eq(it)
        }
        if (searchParam.creators.isNotEmpty()) {
            conds += RBS_AMT_CHG.CREATOR.`in`(searchParam.creators)
        }

        // 수진자명 (like)
        searchParam.patientNm?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_PATIENT.PAT_NM.likeIgnoreCase("%$it%")
        }

        // 검사코드
        searchParam.tstCd?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_AMT_CHG.TST_CD.eq(it)
        }

        // 승인상태
        searchParam.lastApprStatCd?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_AMT_CHG.LAST_APPR_STAT_CD.eq(it)
        }

        // 변경사유코드
        searchParam.priceChangeCd?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_AMT_CHG.PRICE_CHANGE_CD.eq(it)
        }

        // 검사항목 대분류
        searchParam.tstLargeCateCd?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_AMT_CHG.TST_CD.`in`(
                DSL.select(BTS_ITEM.TST_CD)
                    .from(BTS_ITEM)
                    .where(BTS_ITEM.TST_LARGE_CATE_CD.eq(it))
            )
        }

        // 검사항목 중분류
        searchParam.tstMediumCateCd?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_AMT_CHG.TST_CD.`in`(
                DSL.select(BTS_ITEM.TST_CD)
                    .from(BTS_ITEM)
                    .where(BTS_ITEM.TST_MEDIUM_CATE_CD.eq(it))
            )
        }

        // 검사부서
        searchParam.deptCd?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_AMT_CHG.TST_CD.`in`(
                DSL.select(BBS_DEPT_TST_ITEM.TST_CD)
                    .from(BBS_DEPT_TST_ITEM)
                    .where(BBS_DEPT_TST_ITEM.DEPT_CD.eq(it))
            )
        }

        return conds
    }

    private fun applyPaging(
        q: SelectLimitStep<out Record>,
        pageable: Pageable
    ): Query {
        return if (pageable.isUnpaged) {
            q
        } else {
            q.limit(pageable.pageSize).offset(pageable.offset)
        }
    }

    override suspend fun updateToInProgressWithCAS(
        amtChgId: String,
        apprInfoNo: Long,
        currApprSeq: Int,
        apprSubmsEmpNo: String,
        apprLvlCd: String,
        updater: String
    ): Long? {
        val query = dslContext.update(RBS_AMT_CHG)
            .set(RBS_AMT_CHG.LAST_APPR_STAT_CD, ApprovalStatus.IN_PROGRESS.code)
            .set(RBS_AMT_CHG.APPR_INFO_NO, apprInfoNo)
            .set(RBS_AMT_CHG.CURR_APPR_SEQ, currApprSeq)
            .set(RBS_AMT_CHG.APPR_SUBMS_EMP_NO, apprSubmsEmpNo)
            .set(RBS_AMT_CHG.APPR_SUBMS_DTIME, java.time.LocalDateTime.now())
            .set(RBS_AMT_CHG.APPR_LVL_CD, apprLvlCd)
            .set(RBS_AMT_CHG.UPDATER, updater)
            .set(RBS_AMT_CHG.UPDATE_DTIME, java.time.LocalDateTime.now())
            .where(RBS_AMT_CHG.AMT_CHG_ID.eq(amtChgId))
            .and(RBS_AMT_CHG.LAST_APPR_STAT_CD.eq(ApprovalStatus.TEMPORARY.code))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle()
    }

    override suspend fun deleteWithCAS(
        amtChgId: String,
        lastApprStatCd: String
    ): Long? {
        val query = dslContext.deleteFrom(RBS_AMT_CHG)
            .where(RBS_AMT_CHG.AMT_CHG_ID.eq(amtChgId))
            .and(RBS_AMT_CHG.LAST_APPR_STAT_CD.eq(lastApprStatCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle()
    }

    override suspend fun incrementApprSeqWithCAS(
        amtChgId: String,
        currentSeq: Int,
        newSeq: Int,
        updater: String
    ): Long? {
        val query = dslContext.update(RBS_AMT_CHG)
            .set(RBS_AMT_CHG.CURR_APPR_SEQ, newSeq)
            .set(RBS_AMT_CHG.UPDATER, updater)
            .set(RBS_AMT_CHG.UPDATE_DTIME, java.time.LocalDateTime.now())
            .where(RBS_AMT_CHG.AMT_CHG_ID.eq(amtChgId))
            .and(RBS_AMT_CHG.CURR_APPR_SEQ.eq(currentSeq))
            .and(RBS_AMT_CHG.LAST_APPR_STAT_CD.eq(ApprovalStatus.IN_PROGRESS.code))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle()
    }

    override suspend fun completeApprovalWithCAS(
        amtChgId: String,
        currentSeq: Int,
        updater: String
    ): Long? {
        val query = dslContext.update(RBS_AMT_CHG)
            .set(RBS_AMT_CHG.LAST_APPR_STAT_CD, ApprovalStatus.COMPLETED.code)
            .set(RBS_AMT_CHG.TST_ITEM_SET_YN, true)
            .set(RBS_AMT_CHG.UPDATER, updater)
            .set(RBS_AMT_CHG.UPDATE_DTIME, java.time.LocalDateTime.now())
            .where(RBS_AMT_CHG.AMT_CHG_ID.eq(amtChgId))
            .and(RBS_AMT_CHG.CURR_APPR_SEQ.eq(currentSeq))
            .and(RBS_AMT_CHG.LAST_APPR_STAT_CD.eq(ApprovalStatus.IN_PROGRESS.code))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle()
    }
}
