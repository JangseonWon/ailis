package com.idrsys.ailis.req.adapter.repository.tstItem

import com.idrsys.ailis.req.adapter.persistence.condition.TstDocConditions
import com.idrsys.ailis.req.adapter.persistence.mapper.*
import com.idrsys.ailis.req.adapter.persistence.mapper.toBillingRequestDetail
import com.idrsys.ailis.req.adapter.persistence.mapper.toLimsDraftItemInfo
import com.idrsys.ailis.req.adapter.persistence.mapper.toBtsItemSimpleResponse
import com.idrsys.ailis.req.adapter.persistence.mapper.toStandardChargeInfo
import com.idrsys.ailis.req.adapter.persistence.mapper.toTstItemInfo
import com.idrsys.ailis.req.adapter.persistence.mapper.toTstItemListInfo
import com.idrsys.ailis.req.adapter.persistence.mapper.toUnbilledDemandSummary
import com.idrsys.ailis.req.application.dto.query.*
import com.idrsys.ailis.req.application.dto.request.tstItem.LimsApplyBulkCommand
import com.idrsys.ailis.req.application.dto.query.CustomerChargeInfo
import com.idrsys.ailis.req.application.dto.query.StandardChargeInfo
import com.idrsys.ailis.req.application.dto.request.btsItem.BtsItemSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.BillingRequestDetail
import com.idrsys.ailis.req.application.dto.request.inner.BillingRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.ClosedDemandSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.UnbilledDemandSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.UnbilledDemandSummary
import com.idrsys.ailis.req.application.dto.request.linkInfo.ApiRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemSearchParam
import com.idrsys.ailis.req.application.dto.response.BtsItemSimpleResponse
import com.idrsys.ailis.req.application.dto.request.tstItem.ChargeMismatchSearchParam
import com.idrsys.ailis.req.application.dto.request.tstItem.ChargeRecalcItem
import com.idrsys.ailis.req.application.dto.response.TstItemStatusResponse
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.domain.model.TstItem
import com.idrsys.ailis.req.generated.jooq.tables.BbsSpcm.BBS_SPCM
import com.idrsys.ailis.req.generated.jooq.tables.RbsSpcm.RBS_SPCM
import com.idrsys.ailis.req.generated.jooq.tables.RbsRefItem.RBS_REF_ITEM
import com.idrsys.ailis.req.generated.jooq.tables.BtsItem.BTS_ITEM
import com.idrsys.ailis.req.generated.jooq.tables.RbsPatient.RBS_PATIENT
import com.idrsys.ailis.req.generated.jooq.tables.BtsStndCharge.BTS_STND_CHARGE
import com.idrsys.ailis.req.generated.jooq.tables.RbsTstItem.RBS_TST_ITEM
import com.idrsys.ailis.req.generated.jooq.tables.RbsAmtChg.RBS_AMT_CHG
import com.idrsys.ailis.req.generated.jooq.tables.TbsTstReport.TBS_TST_REPORT
import com.idrsys.ailis.req.generated.jooq.tables.BbsDeptTstItem.BBS_DEPT_TST_ITEM
import com.idrsys.ailis.req.generated.jooq.tables.BbsWrklist.BBS_WRKLIST
import com.idrsys.ailis.req.generated.jooq.tables.BbsWrklistItm.BBS_WRKLIST_ITM
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.Field
import org.jooq.impl.DSL
import org.jooq.Record
import org.jooq.Query
import org.jooq.SelectLimitStep
import org.jooq.SortField
import org.springframework.data.domain.Pageable
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Repository
class TstItemCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient,
    private val salesServicePort: SalesServicePort
) : TstItemCustomRepository {

    /**
     * 의뢰서/동의서 등록여부 계산 필드.
     *
     * `rbs_patient.req_reg_yn` / `agmt_reg_yn` 플래그를 쓰지 않는다.
     * 그 플래그는 i-MED 수신·FO 저장·BO 저장이 각자 갱신해서 실제 S3 매핑 상태와 어긋난다.
     * 화면에 Y/N 으로 노출되는 값이므로 `tst_scm.rbs_tst_doc` 존재 여부로 계산한다.
     *
     * 별칭을 기존 컬럼명(`agmt_reg_yn`, `req_reg_yn`)과 똑같이 유지해 Row 매퍼를 그대로 쓴다.
     * 상관 조건은 조인에 의존하지 않도록 구동 테이블(RBS_TST_ITEM)의 키로 건다.
     */
    private val agmtRegYnField: Field<Boolean> = DSL.field(
        TstDocConditions.consentFormExists(RBS_TST_ITEM.TST_REQ_DT, RBS_TST_ITEM.TST_REQ_NO)
    ).`as`("agmt_reg_yn")

    private val reqRegYnField: Field<Boolean> = DSL.field(
        TstDocConditions.requestFormExists(RBS_TST_ITEM.TST_REQ_DT, RBS_TST_ITEM.TST_REQ_NO)
    ).`as`("req_reg_yn")

    private val tstItemSortFieldMap: Map<String, Field<*>> = mapOf(
        "tstReqDt"     to RBS_TST_ITEM.TST_REQ_DT,
        "tstReqNo"     to RBS_TST_ITEM.TST_REQ_NO,
        "reqStatCd"    to RBS_TST_ITEM.TST_REQ_STAT_CD,
        "tstCd"        to RBS_TST_ITEM.TST_CD,
        "spcmCd"       to RBS_TST_ITEM.SPCM_CD,
        "creator"      to RBS_TST_ITEM.CREATOR,
        "createDtime"  to RBS_TST_ITEM.CREATE_DTIME,
        "tstTatDt"     to RBS_TST_ITEM.TST_TAT_DT,
        "limsTatDt"    to RBS_TST_ITEM.LIMS_TAT_DT,
        "awbNo"        to RBS_TST_ITEM.AWB_NO,
        "patNm"        to RBS_PATIENT.PAT_NM,
        "custCd"       to RBS_PATIENT.CUST_CD,
        "patBday"      to RBS_PATIENT.PAT_BDAY,
        "hospChartNo"  to RBS_PATIENT.HOSP_CHART_NO,
        "directAcctCd" to RBS_PATIENT.DIRECT_ACCT_CD,
        "mediSbjtNm"   to RBS_PATIENT.MEDI_SBJT_NM,
        "memo"         to RBS_PATIENT.MEMO,
        "agmtRegYn"    to agmtRegYnField,
        "reqRegYn"     to reqRegYnField,
        "tstNm"        to BTS_ITEM.TST_NM,
        "spcmNm"       to BBS_SPCM.SPCM_NM,
    )

    override suspend fun findBtsItemSimpleList(searchParam: BtsItemSearchParam): List<BtsItemSimpleResponse> {
        var condition: Condition = DSL.trueCondition()

        searchParam.useYn?.let {
            condition = condition.and(BTS_ITEM.USE_YN.eq(it))
        }
        searchParam.tstCd?.takeIf { it.isNotBlank() }?.let {
            condition = condition.and(BTS_ITEM.TST_CD.likeIgnoreCase("%$it%"))
        }
        searchParam.tstNm?.takeIf { it.isNotBlank() }?.let {
            condition = condition.and(BTS_ITEM.TST_NM.likeIgnoreCase("%$it%"))
        }

        val query = dslContext.select(
            BTS_ITEM.TST_CD,
            BTS_ITEM.TST_NM
        )
            .from(BTS_ITEM)
            .where(condition)
            .orderBy(BTS_ITEM.TST_CD.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toBtsItemSimpleResponse() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findTstItemsByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): List<TstItemInfo> {
        val query = dslContext.select(
            RBS_TST_ITEM.asterisk(),
            BTS_ITEM.TST_NM.`as`("tst_nm"),
            BBS_SPCM.SPCM_NM.`as`("spcm_nm")
        )
            .from(RBS_TST_ITEM)
            .innerJoin(BTS_ITEM).on(RBS_TST_ITEM.TST_CD.eq(BTS_ITEM.TST_CD))
            .leftJoin(BBS_SPCM).on(RBS_TST_ITEM.SPCM_CD.eq(BBS_SPCM.SPCM_CD))
            .where(RBS_TST_ITEM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_TST_ITEM.TST_REQ_NO.eq(tstReqNo))
            .orderBy(RBS_TST_ITEM.TST_CD.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTstItemInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun countTstItems(searchParam: TstItemSearchParam): Long {
        val conditions = buildConditions(searchParam)

        val query = dslContext.selectCount()
            .from(RBS_TST_ITEM)
            .innerJoin(RBS_PATIENT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .innerJoin(BTS_ITEM).on(RBS_TST_ITEM.TST_CD.eq(BTS_ITEM.TST_CD))
            .leftOuterJoin(RBS_AMT_CHG).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_AMT_CHG.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_AMT_CHG.TST_REQ_NO))
                    .and(RBS_TST_ITEM.TST_CD.eq(RBS_AMT_CHG.TST_CD))
            )
            .where(conditions)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, java.lang.Long::class.java)!!.toLong() }
            .one()
            .awaitSingle()
    }

    override suspend fun findTstItems(
        searchParam: TstItemSearchParam,
        pageable: Pageable
    ): List<TstItemListInfo> {
        val conditions = buildConditions(searchParam)

        val query = dslContext.select(
            RBS_TST_ITEM.TST_ITEM_ID,
            RBS_TST_ITEM.TST_REQ_DIV_CD.`as`("req_div_cd"),
            RBS_TST_ITEM.TST_REQ_STAT_CD.`as`("req_stat_cd"),
            RBS_TST_ITEM.TST_REQ_DT,
            RBS_TST_ITEM.TST_REQ_NO,
            RBS_PATIENT.CUST_CD,
            RBS_PATIENT.DIRECT_ACCT_CD,
            RBS_PATIENT.DIRECT_ACCT_BAR,
            RBS_PATIENT.PAT_NM,
            RBS_PATIENT.PAT_AGE,
            RBS_PATIENT.PAT_GENDER_CD,
            RBS_PATIENT.PAT_BDAY,
            RBS_PATIENT.HOSP_CHART_NO,
            RBS_PATIENT.MEDI_SBJT_NM,
            RBS_PATIENT.MEMO,
            agmtRegYnField,
            reqRegYnField,
            RBS_TST_ITEM.SPCM_CD,
            BBS_SPCM.SPCM_NM.`as`("spcm_nm"),
            RBS_TST_ITEM.TST_CD,
            BTS_ITEM.TST_NM,
            BTS_ITEM.INSU_CD,
            RBS_TST_ITEM.STND_PRICE,
            RBS_TST_ITEM.DEMAND_CHARGE,
            RBS_TST_ITEM.SUPVAL,
            RBS_TST_ITEM.ADDTAX,
            RBS_TST_ITEM.TST_TAT_DT,
            RBS_TST_ITEM.LIMS_TAT_DT,
            RBS_AMT_CHG.AFTER_CHANGE_PRICE.`as`("changed_price"),
            RBS_TST_ITEM.CHARGE_CHANGE_CD,
            RBS_AMT_CHG.APPR_LVL_CD.`as`("appr_step"),
            RBS_AMT_CHG.APPR_SUBMS_DTIME.`as`("appr_dtime"),
            RBS_AMT_CHG.LAST_APPR_STAT_CD.`as`("appr_stat_cd"),
            RBS_TST_ITEM.CREATOR,
            RBS_TST_ITEM.CREATE_DTIME,
            TBS_TST_REPORT.LIMS_RCV_DTIME,
            RBS_TST_ITEM.AWB_NO,
            RBS_TST_ITEM.AWB_COM
        )
            .from(RBS_TST_ITEM)
            .innerJoin(RBS_PATIENT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .innerJoin(BTS_ITEM).on(RBS_TST_ITEM.TST_CD.eq(BTS_ITEM.TST_CD))
            .leftJoin(BBS_SPCM).on(RBS_TST_ITEM.SPCM_CD.eq(BBS_SPCM.SPCM_CD))
            .leftOuterJoin(RBS_AMT_CHG).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_AMT_CHG.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_AMT_CHG.TST_REQ_NO))
                    .and(RBS_TST_ITEM.TST_CD.eq(RBS_AMT_CHG.TST_CD))
            )
            .leftJoin(TBS_TST_REPORT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(TBS_TST_REPORT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(TBS_TST_REPORT.TST_REQ_NO))
                    .and(RBS_TST_ITEM.TST_CD.eq(TBS_TST_REPORT.TST_CD))
            )
            .where(conditions)
            .orderBy(resolveSortFields(pageable, listOf(
                RBS_TST_ITEM.TST_REQ_DT.desc(),
                RBS_TST_ITEM.TST_REQ_NO.desc(),
                RBS_TST_ITEM.TST_CD.asc()
            )))
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTstItemListInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun cancelByTstReqDtAndTstReqNo(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        worker: String,
        now: java.time.LocalDateTime
    ): Int {
        val query = dslContext.update(RBS_TST_ITEM)
            .set(RBS_TST_ITEM.TST_REQ_STAT_CD, "RQST_C")
            .set(RBS_TST_ITEM.LIMS_APPLY_CD, "LACD_DRAFT")
            .set(RBS_TST_ITEM.UPDATER, worker)
            .set(RBS_TST_ITEM.UPDATE_DTIME, now)
            .where(RBS_TST_ITEM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_TST_ITEM.TST_REQ_NO.eq(tstReqNo))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun deleteByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Int {
        val query = dslContext.deleteFrom(RBS_TST_ITEM)
            .where(RBS_TST_ITEM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_TST_ITEM.TST_REQ_NO.eq(tstReqNo))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun deleteByTstReqDtAndTstReqNoAndTstCd(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String
    ): Int {
        val query = dslContext.deleteFrom(RBS_TST_ITEM)
            .where(RBS_TST_ITEM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_TST_ITEM.TST_REQ_NO.eq(tstReqNo))
            .and(RBS_TST_ITEM.TST_CD.eq(tstCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun deleteByTstReqDtAndTstReqNoAndTstCds(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCds: List<String>
    ): Int {
        // Handle empty list edge case
        if (tstCds.isEmpty()) {
            return 0
        }

        val query = dslContext.deleteFrom(RBS_TST_ITEM)
            .where(RBS_TST_ITEM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_TST_ITEM.TST_REQ_NO.eq(tstReqNo))
            .and(RBS_TST_ITEM.TST_CD.`in`(tstCds))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    private fun buildConditions(searchParam: TstItemSearchParam): List<Condition> {
        val conds = mutableListOf<Condition>()

        // 0. 의뢰일자, 의뢰번호 정확히 일치 (우선 적용)
        searchParam.tstReqDt?.takeIf { it.isNotBlank() }?.let {
            val reqDt = LocalDate.parse(it)
            conds += RBS_TST_ITEM.TST_REQ_DT.eq(reqDt)
        }
        searchParam.tstReqNo?.let {
            conds += RBS_TST_ITEM.TST_REQ_NO.eq(it)
        }

        // 1. 의뢰일자 범위
        searchParam.startTstReqDt?.takeIf { it.isNotBlank() }?.let {
            val startDate = LocalDate.parse(it)
            conds += RBS_TST_ITEM.TST_REQ_DT.ge(startDate)
        }
        searchParam.endTstReqDt?.takeIf { it.isNotBlank() }?.let {
            val endDate = LocalDate.parse(it)
            conds += RBS_TST_ITEM.TST_REQ_DT.le(endDate)
        }

        // 2. 등록일자 범위 (RBS_AMT_CHG.CREATE_DTIME)
        searchParam.startCreateDt?.takeIf { it.isNotBlank() }?.let {
            val startDateTime = LocalDate.parse(it).atStartOfDay()
            conds += RBS_AMT_CHG.CREATE_DTIME.ge(startDateTime)
        }
        searchParam.endCreateDt?.takeIf { it.isNotBlank() }?.let {
            val endDateTime = LocalDate.parse(it).atTime(23, 59, 59, 999999999)
            conds += RBS_AMT_CHG.CREATE_DTIME.lessOrEqual(endDateTime)
        }

        // 3. 의뢰번호 범위
        val startTstReqNo = searchParam.startTstReqNo
        val endTstReqNo = searchParam.endTstReqNo
        if (startTstReqNo != null && endTstReqNo != null) {
            conds += RBS_TST_ITEM.TST_REQ_NO.ge(startTstReqNo)
            conds += RBS_TST_ITEM.TST_REQ_NO.le(endTstReqNo)
        } else if (startTstReqNo != null) {
            conds += RBS_TST_ITEM.TST_REQ_NO.eq(startTstReqNo)
        } else if (endTstReqNo != null) {
            conds += RBS_TST_ITEM.TST_REQ_NO.le(endTstReqNo)
        }

        // 4. 고객코드 (재수탁거래처)
        searchParam.custCd?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_PATIENT.CUST_CD.eq(it)
        }
        if (searchParam.custCds.isNotEmpty()) {
            conds += RBS_PATIENT.CUST_CD.`in`(searchParam.custCds)
        }

        // 5. 직접거래처코드
        searchParam.directAcctCd?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_PATIENT.DIRECT_ACCT_CD.eq(it)
        }
        if (searchParam.directAcctCds.isNotEmpty()) {
            conds += RBS_PATIENT.DIRECT_ACCT_CD.`in`(searchParam.directAcctCds)
        }

        // 6. 등록자
        searchParam.creator?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_TST_ITEM.CREATOR.eq(it)
        }
        if (searchParam.creators.isNotEmpty()) {
            conds += RBS_TST_ITEM.CREATOR.`in`(searchParam.creators.map { DSL.inline(it) })
        }

        // 7. 수진자명 (like)
        searchParam.patNm?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_PATIENT.PAT_NM.likeIgnoreCase("%$it%")
        }

        // 7-1. 차트번호 (like)
        searchParam.hospChartNo?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_PATIENT.HOSP_CHART_NO.likeIgnoreCase("%$it%")
        }

        // 8. 구분 (의뢰구분코드)
        searchParam.reqDivCd?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_TST_ITEM.TST_REQ_DIV_CD.eq(it)
        }

        // 9. 변경사유코드
        searchParam.chargeChangeCd?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_TST_ITEM.CHARGE_CHANGE_CD.eq(it)
        }

        // 10. 승인단계
        searchParam.apprStep?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_AMT_CHG.APPR_LVL_CD.eq(it)
        }

        // 11. 검사부서 (bbs_dept_tst_item을 통해 필터)
        searchParam.tstDeptCd?.takeIf { it.isNotBlank() }?.let { deptCd ->
            conds += RBS_TST_ITEM.TST_CD.`in`(
                DSL.select(BBS_DEPT_TST_ITEM.TST_CD)
                    .from(BBS_DEPT_TST_ITEM)
                    .where(BBS_DEPT_TST_ITEM.DEPT_CD.eq(deptCd))
            )
        }

        // 12. 워크리스트 코드 (bbs_wrklist + bbs_wrklist_itm을 통해 필터)
        if (searchParam.wrklstCds.isNotEmpty()) {
            conds += RBS_TST_ITEM.TST_CD.`in`(
                DSL.select(BBS_WRKLIST_ITM.TST_CD)
                    .from(BBS_WRKLIST)
                    .join(BBS_WRKLIST_ITM)
                        .on(BBS_WRKLIST.WRKLIST_CD.eq(BBS_WRKLIST_ITM.WRKLIST_CD))
                    .where(BBS_WRKLIST.WRKLIST_CD.`in`(searchParam.wrklstCds.map { DSL.inline(it) }))
            )
        }

        searchParam.tstCd?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_TST_ITEM.TST_CD.eq(it)
        }

        if (searchParam.tstCds.isNotEmpty()) {
            conds += RBS_TST_ITEM.TST_CD.`in`(searchParam.tstCds.map { DSL.inline(it) })
        }

        searchParam.genomeRegNo?.takeIf { it.isNotBlank() }?.let { raw ->
            val stripped = raw.replace("-", "")
            if (stripped.length == 15) {
                val parsedDate = runCatching {
                    LocalDate.parse(stripped.take(8), DateTimeFormatter.ofPattern("yyyyMMdd"))
                }.getOrNull()
                val parsedReqNo = stripped.drop(8).toLongOrNull()
                if (parsedDate != null && parsedReqNo != null) {
                    conds += RBS_PATIENT.DIRECT_ACCT_BAR.eq(stripped)
                        .or(
                            RBS_TST_ITEM.TST_REQ_DT.eq(parsedDate)
                                .and(RBS_TST_ITEM.TST_REQ_NO.eq(parsedReqNo))
                        )
                } else {
                    conds += DSL.falseCondition()
                }
            } else {
                conds += DSL.falseCondition()
            }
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

    private fun resolveSortFields(
        pageable: Pageable,
        defaults: List<SortField<*>>
    ): List<SortField<*>> {
        if (!pageable.sort.isSorted) return defaults
        val resolved = pageable.sort.mapNotNull { order ->
            tstItemSortFieldMap[order.property]?.let {
                if (order.isAscending) it.asc() else it.desc()
            }
        }
        return resolved.ifEmpty { defaults }
    }

    override suspend fun findTstItemById(tstItemId: String): TstItemInfo? {
        val query = dslContext.select(
            RBS_TST_ITEM.asterisk(),
            BTS_ITEM.TST_NM.`as`("tst_nm"),
            BBS_SPCM.SPCM_NM.`as`("spcm_nm")
        )
            .from(RBS_TST_ITEM)
            .innerJoin(BTS_ITEM).on(RBS_TST_ITEM.TST_CD.eq(BTS_ITEM.TST_CD))
            .leftJoin(BBS_SPCM).on(RBS_TST_ITEM.SPCM_CD.eq(BBS_SPCM.SPCM_CD))
            .where(RBS_TST_ITEM.TST_ITEM_ID.eq(tstItemId))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTstItemInfo() }
            .one()
            .awaitSingleOrNull()
    }

    override suspend fun findTstItemsByIds(ids: List<String>): List<TstItemInfo> {
        if (ids.isEmpty()) {
            return emptyList()
        }

        val query = dslContext.select(
            RBS_TST_ITEM.asterisk(),
            BTS_ITEM.TST_NM.`as`("tst_nm"),
            BBS_SPCM.SPCM_NM.`as`("spcm_nm")
        )
            .from(RBS_TST_ITEM)
            .innerJoin(BTS_ITEM).on(RBS_TST_ITEM.TST_CD.eq(BTS_ITEM.TST_CD))
            .leftJoin(BBS_SPCM).on(RBS_TST_ITEM.SPCM_CD.eq(BBS_SPCM.SPCM_CD))
            .where(RBS_TST_ITEM.TST_ITEM_ID.`in`(ids))
            .orderBy(RBS_TST_ITEM.TST_REQ_DT.asc(), RBS_TST_ITEM.TST_REQ_NO.asc(), RBS_TST_ITEM.TST_CD.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTstItemInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findTstItemsByTstReqDtAndTstReqNoPairs(tstReqDtAndTstReqNoPairs: List<Pair<LocalDate, Long>>): List<TstItemInfo> {
        if (tstReqDtAndTstReqNoPairs.isEmpty()) {
            return emptyList()
        }

        val conditions = tstReqDtAndTstReqNoPairs.map { (dt, no) ->
            RBS_TST_ITEM.TST_REQ_DT.eq(dt).and(RBS_TST_ITEM.TST_REQ_NO.eq(no))
        }

        val query = dslContext.select(
            RBS_TST_ITEM.asterisk(),
            BTS_ITEM.TST_NM.`as`("tst_nm"),
            BBS_SPCM.SPCM_NM.`as`("spcm_nm")
        )
            .from(RBS_TST_ITEM)
            .innerJoin(BTS_ITEM).on(RBS_TST_ITEM.TST_CD.eq(BTS_ITEM.TST_CD))
            .leftJoin(BBS_SPCM).on(RBS_TST_ITEM.SPCM_CD.eq(BBS_SPCM.SPCM_CD))
            .where(DSL.or(conditions))
            .orderBy(RBS_TST_ITEM.TST_REQ_DT.asc(), RBS_TST_ITEM.TST_REQ_NO.asc(), RBS_TST_ITEM.TST_CD.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTstItemInfo() }
            .all()
            .asFlow()
            .toList()
    }

    // --- Unbilled Demand (Inner API) ---
    override fun findUnbilledDemandSummary(
        searchParam: UnbilledDemandSearchParam
    ): Flow<UnbilledDemandSummary> {
        val conditions = buildUnbilledDemandConditions(searchParam)

        // RQDV_PR / NON_PR 2그룹으로 묶는 CASE WHEN 표현식
        val tstReqDivCdCase = DSL.case_()
            .`when`(RBS_TST_ITEM.TST_REQ_DIV_CD.eq(DSL.inline("RQDV_PR")), DSL.inline("RQDV_PR"))
            .otherwise(DSL.inline("NON_PR"))

        val demandTypeCase = DSL.case_()
            .`when`(RBS_TST_ITEM.TST_REQ_DIV_CD.eq(DSL.inline("RQDV_PR")), DSL.inline("30"))
            .otherwise(DSL.inline("10"))

        val query = dslContext.select(
            RBS_PATIENT.CUST_CD.`as`("cust_cd"),
            DSL.sum(RBS_TST_ITEM.STND_PRICE).`as`("stnd_price"),
            DSL.sum(RBS_TST_ITEM.SUPVAL).`as`("supval"),
            DSL.sum(RBS_TST_ITEM.ADDTAX).`as`("addtax"),
            DSL.sum(RBS_TST_ITEM.DEMAND_CHARGE).`as`("demand_charge"),
            DSL.count().`as`("request_count"),
            tstReqDivCdCase.`as`("tst_req_div_cd"),
            demandTypeCase.`as`("demand_type"),
            RBS_TST_ITEM.CRCY_CD.`as`("crcy_cd")
        )
            .from(RBS_TST_ITEM)
            .join(RBS_PATIENT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .where(conditions)
            .groupBy(RBS_PATIENT.CUST_CD, tstReqDivCdCase, demandTypeCase, RBS_TST_ITEM.CRCY_CD)
            .orderBy(RBS_PATIENT.CUST_CD.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .fetch()
            .all()
            .map { row -> row.toUnbilledDemandSummary() }
            .asFlow()
    }

    override fun findClosedDemandSummary(
        searchParam: ClosedDemandSearchParam
    ): Flow<UnbilledDemandSummary> {
        val conditions = buildClosedDemandConditions(searchParam)

        val tstReqDivCdCase = DSL.case_()
            .`when`(RBS_TST_ITEM.TST_REQ_DIV_CD.eq(DSL.inline("RQDV_PR")), DSL.inline("RQDV_PR"))
            .otherwise(DSL.inline("NON_PR"))

        val demandTypeCase = DSL.case_()
            .`when`(RBS_TST_ITEM.TST_REQ_DIV_CD.eq(DSL.inline("RQDV_PR")), DSL.inline("30"))
            .otherwise(DSL.inline("10"))

        val query = dslContext.select(
            RBS_PATIENT.CUST_CD.`as`("cust_cd"),
            DSL.sum(RBS_TST_ITEM.STND_PRICE).`as`("stnd_price"),
            DSL.sum(RBS_TST_ITEM.SUPVAL).`as`("supval"),
            DSL.sum(RBS_TST_ITEM.ADDTAX).`as`("addtax"),
            DSL.sum(RBS_TST_ITEM.DEMAND_CHARGE).`as`("demand_charge"),
            DSL.count().`as`("request_count"),
            tstReqDivCdCase.`as`("tst_req_div_cd"),
            demandTypeCase.`as`("demand_type"),
            RBS_TST_ITEM.CRCY_CD.`as`("crcy_cd")
        )
            .from(RBS_TST_ITEM)
            .join(RBS_PATIENT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .where(conditions)
            .groupBy(RBS_PATIENT.CUST_CD, tstReqDivCdCase, demandTypeCase, RBS_TST_ITEM.CRCY_CD)
            .orderBy(RBS_PATIENT.CUST_CD.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .fetch()
            .all()
            .map { row -> row.toUnbilledDemandSummary() }
            .asFlow()
    }

    private fun buildUnbilledDemandConditions(
        searchParam: UnbilledDemandSearchParam
    ): List<Condition> {
        val conditions = mutableListOf<Condition>()

        // Unbilled condition: closingCd = "CLCD_N"
        conditions.add(RBS_TST_ITEM.CLOSING_CD.eq("CLCD_N"))
        conditions.add(RBS_TST_ITEM.TST_REQ_STAT_CD.ne("RQST_C"))

        // Date range filter
        conditions.add(RBS_TST_ITEM.TST_REQ_DT.between(searchParam.startDt, searchParam.endDt))

        // Customer code filter (optional)
        searchParam.custCds?.takeIf { it.isNotEmpty() }?.let {
            conditions.add(RBS_PATIENT.CUST_CD.`in`(it.map { v -> DSL.inline(v) }))
        }

        return conditions
    }

    private fun buildClosedDemandConditions(
        searchParam: ClosedDemandSearchParam
    ): List<Condition> {
        val conditions = mutableListOf<Condition>()

        // Closed condition: closingCd = "CLCD_Y"
        conditions.add(RBS_TST_ITEM.CLOSING_CD.eq("CLCD_Y"))
        conditions.add(RBS_TST_ITEM.TST_REQ_STAT_CD.ne("RQST_C"))

        // Date range filter
        conditions.add(RBS_TST_ITEM.TST_REQ_DT.between(searchParam.startDt, searchParam.endDt))

        // Customer code filter (optional)
        searchParam.custCds?.takeIf { it.isNotEmpty() }?.let {
            conditions.add(RBS_PATIENT.CUST_CD.`in`(it.map { v -> DSL.inline(v) }))
        }

        return conditions
    }


    // tstItem + 수가 조회 (기준수가 + 고객수가 적용)
    override suspend fun fetchAndApplyCharges(tstItems: List<TstItem>, custCd: String, tstReqDt: LocalDate) {
        if (tstItems.isEmpty()) return

        // Step 1: tstCds distinct
        val tstCds = tstItems.map { it.tstCd }.distinct()

        // Step 2: ALWAYS fetch standard charges (for stnd_price and insure_price)
        val standardChargeMap = fetchActiveCharges(tstCds)

        // Step 3: Conditionally fetch customer charges (for override)
        val customerChargeMap = fetchCustomerCharges(custCd, tstCds, tstReqDt)

        // Step 4: Apply charges in two steps
        tstItems.forEach { tstItem ->
            val standardCharge = standardChargeMap[tstItem.tstCd]

            // First: Apply standard charge (base values)
            if (standardCharge != null) {
                applyStandardCharge(tstItem, standardCharge)

                // Second: Override with customer charge if exists
                val customerCharge = customerChargeMap[tstItem.tstCd]
                if (customerCharge != null) {
                    applyCustomerChargeOverride(tstItem, customerCharge)
                }
            }
            // If no standard charge found, skip (retain initial values)
        }
    }

    /**
     * Returns map of tstCd -> StandardChargeInfo 오늘자 유효한 수가.
     * WHERE apply_end_dt >= now() AND apply_start_dt <= now()
     * 여러 개 검색 된다면 최신값 group by.
     */
    private suspend fun fetchActiveCharges(tstCds: List<String>): Map<String, StandardChargeInfo> {
        if (tstCds.isEmpty()) return emptyMap()

        val today = LocalDate.now()

        val query = dslContext.select(
            BTS_STND_CHARGE.TST_CD,
            BTS_STND_CHARGE.STND_PRICE, // 기준수가
            BTS_STND_CHARGE.INSURE_PRICE, // 보험수가
            BTS_STND_CHARGE.SUPVAL, // 공급가액
            BTS_STND_CHARGE.ADDTAX // 부가세
        )
            .from(BTS_STND_CHARGE)
            .where(BTS_STND_CHARGE.TST_CD.`in`(tstCds))
            .and(BTS_STND_CHARGE.APPLY_START_DT.lessOrEqual(today))
            .and(BTS_STND_CHARGE.APPLY_END_DT.greaterOrEqual(today))
            .orderBy(
                BTS_STND_CHARGE.TST_CD.asc(),
                BTS_STND_CHARGE.APPLY_START_DT.desc(),
                BTS_STND_CHARGE.APPLY_END_DT.desc()
            )

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        val allCharges = sql
            .map { row, _ -> row.toStandardChargeInfo() }
            .all()
            .asFlow()
            .toList()

        // Group by tstCd, take first (most recent) for each
        return allCharges
            .groupBy { it.tstCd }
            .mapValues { (_, charges) -> charges.first() }
    }

    /**
     * Query customer charges via sales-service
     */
    private suspend fun fetchCustomerCharges(
        custCd: String,
        tstCds: List<String>,
        tstReqDt: LocalDate
    ): Map<String, CustomerChargeInfo> {
        if (tstCds.isEmpty()) return emptyMap()

        val custCharges = try {
            salesServicePort.getCustCharges(
                custCds = listOf(custCd),
                tstCds = tstCds,
                startDt = tstReqDt,
                endDt = tstReqDt
            ) ?: emptyList()
        } catch (e: Exception) {
            // If sales-service is unavailable, continue with standard charges only
            emptyList()
        }

        return custCharges
            .filter { it.tstCd != null }
            .associate { charge ->
                charge.tstCd!! to CustomerChargeInfo(
                    custCd = charge.custCd,
                    tstCd = charge.tstCd,
                    crcyCd = charge.crcyCd ?: "",
                    specialCharge = charge.specialCharge?.toBigDecimal() ?: java.math.BigDecimal.ZERO,
                    supval = charge.supval?.toBigDecimal() ?: java.math.BigDecimal.ZERO,
                    addtax = charge.addtax?.toBigDecimal() ?: java.math.BigDecimal.ZERO
                )
            }
    }

    /**
     * Apply standard charge to TstItem (base values)
     */
    private fun applyStandardCharge(tstItem: TstItem, charge: StandardChargeInfo) {
        tstItem.applyCharges(
            stndPrice = charge.stndPrice,
            insurePrice = charge.insurePrice,
            crcyCd = "CRCY_KRW", // Standard charge is always KRW
            demandCharge = charge.stndPrice, // demand_charge = stnd_price for standard
            supval = charge.supval,
            addtax = charge.addtax
        )
    }

    /**
     * Override specific fields with customer charge
     */
    private fun applyCustomerChargeOverride(tstItem: TstItem, charge: CustomerChargeInfo) {
        tstItem.applyCustomerChargeOverride(
            crcyCd = charge.crcyCd,
            demandCharge = charge.specialCharge,
            supval = charge.supval,
            addtax = charge.addtax
        )
    }

    override suspend fun findTatInfoMap(tstCds: List<String>, tstReqDt: LocalDate): Map<String, TatInfo> {
        if (tstCds.isEmpty()) return emptyMap()

        val query = dslContext
            .select(
                BTS_ITEM.TST_CD,
                BTS_ITEM.TST_TATDAY,
                BTS_ITEM.TST_DAYWEEK
            )
            .distinctOn(BTS_ITEM.TST_CD)
            .from(BTS_ITEM)
            .where(BTS_ITEM.TST_CD.`in`(tstCds))
            .and(BTS_ITEM.USE_YN.isTrue)
            .and(BTS_ITEM.TST_DAYWEEK.isNotNull)
            .and(BTS_ITEM.TST_TATDAY.isNotNull)
            .and(BTS_ITEM.START_DT.lessOrEqual(tstReqDt))
            .and(BTS_ITEM.END_DT.greaterOrEqual(tstReqDt))
            .orderBy(BTS_ITEM.TST_CD.asc(), BTS_ITEM.START_DT.desc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ ->
                val tstCd = row.get("tst_cd", String::class.java)!!
                val tatday = row.get("tst_tatday", Integer::class.java)!!.toInt()
                val dayweek = row.get("tst_dayweek", String::class.java)!!
                tstCd to TatInfo(tstTatday = tatday, tstDayweek = dayweek)
            }
            .all()
            .asFlow()
            .toList()
            .toMap()
    }

    // --- Billing Request (Inner API) ---
    override fun findBillingRequests(
        searchParam: BillingRequestSearchParam
    ): Flow<BillingRequestDetail> {
        val conditions = buildBillingRequestConditions(searchParam)

        val query = dslContext.select(
            RBS_TST_ITEM.TST_ITEM_ID,
            RBS_TST_ITEM.TST_REQ_DT,
            RBS_TST_ITEM.TST_REQ_NO,
            RBS_TST_ITEM.TST_REQ_DIV_CD,
            RBS_PATIENT.CUST_CD,
            RBS_PATIENT.PAT_NM,
            RBS_PATIENT.HOSP_CHART_NO,
            BTS_ITEM.TST_MEDIUM_CATE_CD,
            RBS_TST_ITEM.TST_CD,
            BTS_ITEM.TST_NM,
            RBS_TST_ITEM.STND_PRICE,
            RBS_TST_ITEM.SUPVAL,
            RBS_TST_ITEM.ADDTAX,
            RBS_TST_ITEM.DEMAND_CHARGE,
            RBS_TST_ITEM.CRCY_CD,
            RBS_TST_ITEM.EXRT_PRICE,
            RBS_TST_ITEM.CLOSING_CD,
            RBS_TST_ITEM.CLOSING_SUPVAL,
            RBS_TST_ITEM.CLOSING_ADDTAX,
            RBS_TST_ITEM.CLOSING_DEMAND_CHARGE.`as`("closing_special_charge"),
            RBS_TST_ITEM.CREATOR,
            RBS_TST_ITEM.CREATE_DTIME,
            RBS_TST_ITEM.CLOSING_MEMO
        )
            .from(RBS_TST_ITEM)
            .join(RBS_PATIENT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .join(BTS_ITEM).on(RBS_TST_ITEM.TST_CD.eq(BTS_ITEM.TST_CD))
            .where(conditions)
            .orderBy(
                RBS_TST_ITEM.TST_REQ_DT.desc(),
                RBS_TST_ITEM.TST_REQ_NO.desc(),
                RBS_TST_ITEM.TST_CD.asc()
            )

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .fetch()
            .all()
            .map { row -> row.toBillingRequestDetail() }
            .asFlow()
    }

    private fun buildBillingRequestConditions(
        searchParam: BillingRequestSearchParam
    ): List<Condition> {
        val conditions = mutableListOf<Condition>()

        // Customer code filter (required) — covers representative + constituent accounts
        conditions.add(RBS_PATIENT.CUST_CD.`in`(searchParam.custCds.map { DSL.inline(it) }))

        // Date range filter
        conditions.add(RBS_TST_ITEM.TST_REQ_DT.between(searchParam.startDt, searchParam.endDt))
        if (!searchParam.includeCancelled) {
            conditions.add(RBS_TST_ITEM.TST_REQ_STAT_CD.ne("RQST_C"))
        }

        // Closing code filter (optional)
        searchParam.closingCd?.takeIf { it.isNotBlank() }?.let {
            conditions.add(RBS_TST_ITEM.CLOSING_CD.eq(it))
        }

        // Request division code filter (optional) — "RQDV_PR" or "NON_PR"
        searchParam.tstReqDivCd?.takeIf { it.isNotBlank() }?.let {
            if (it == "RQDV_PR") {
                conditions.add(RBS_TST_ITEM.TST_REQ_DIV_CD.eq("RQDV_PR"))
            } else {
                conditions.add(RBS_TST_ITEM.TST_REQ_DIV_CD.ne("RQDV_PR"))
            }
        }

        // Currency code filter (optional)
        searchParam.crcyCd?.takeIf { it.isNotBlank() }?.let {
            conditions.add(RBS_TST_ITEM.CRCY_CD.eq(it))
        }

        return conditions
    }

    override suspend fun countBillingRequests(
        searchParam: BillingRequestSearchParam
    ): Long {
        val conditions = buildBillingRequestConditions(searchParam)

        val query = dslContext.selectCount()
            .from(RBS_TST_ITEM)
            .join(RBS_PATIENT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .where(conditions)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.get(0, Long::class.java)!! }
            .one()
            .awaitSingleOrNull() ?: 0L
    }

    override suspend fun findBillingRequestsList(
        searchParam: BillingRequestSearchParam,
        pageable: Pageable
    ): List<BillingRequestDetail> {
        val conditions = buildBillingRequestConditions(searchParam)

        val query = dslContext.select(
            RBS_TST_ITEM.TST_ITEM_ID,
            RBS_TST_ITEM.TST_REQ_DT,
            RBS_TST_ITEM.TST_REQ_NO,
            RBS_TST_ITEM.TST_REQ_DIV_CD,
            RBS_PATIENT.CUST_CD,
            RBS_PATIENT.PAT_NM,
            RBS_PATIENT.HOSP_CHART_NO,
            BTS_ITEM.TST_MEDIUM_CATE_CD,
            RBS_TST_ITEM.TST_CD,
            BTS_ITEM.TST_NM,
            RBS_TST_ITEM.STND_PRICE,
            RBS_TST_ITEM.SUPVAL,
            RBS_TST_ITEM.ADDTAX,
            RBS_TST_ITEM.DEMAND_CHARGE,
            RBS_TST_ITEM.CRCY_CD,
            RBS_TST_ITEM.EXRT_PRICE,
            RBS_TST_ITEM.CLOSING_CD,
            RBS_TST_ITEM.CLOSING_SUPVAL,
            RBS_TST_ITEM.CLOSING_ADDTAX,
            RBS_TST_ITEM.CLOSING_DEMAND_CHARGE.`as`("closing_special_charge"),
            RBS_TST_ITEM.CREATOR,
            RBS_TST_ITEM.CREATE_DTIME,
            RBS_TST_ITEM.CLOSING_MEMO
        )
            .from(RBS_TST_ITEM)
            .join(RBS_PATIENT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .join(BTS_ITEM).on(RBS_TST_ITEM.TST_CD.eq(BTS_ITEM.TST_CD))
            .where(conditions)
            .orderBy(
                RBS_TST_ITEM.TST_REQ_DT.desc(),
                RBS_TST_ITEM.TST_REQ_NO.desc(),
                RBS_TST_ITEM.TST_CD.asc()
            )
            .limit(pageable.pageSize)
            .offset(pageable.offset.toInt())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .fetch()
            .all()
            .map { row -> row.toBillingRequestDetail() }
            .asFlow()
            .toList()
    }

    // --- TstItem Closing (Inner API) ---
    override suspend fun bulkUpdateClosingInfo(
        custCds: List<String>,
        startDt: LocalDate,
        endDt: LocalDate,
        exrtId: Long?,
        stndExrt: BigDecimal?,
        closingMemo: String?,
        closingUser: String,
        tstReqDivCd: String?,
        crcyCd: String?,
    ): Int {
        if (custCds.isEmpty()) return 0

        val now = LocalDateTime.now()
        val exchangeRate = stndExrt ?: BigDecimal.ONE

        // Subquery conditions 리스트로 먼저 모은 후 한 번에 쿼리 생성 (SelectConditionStep 재할당 방지)
        val subConditions = mutableListOf<org.jooq.Condition>()
        subConditions.add(RBS_PATIENT.CUST_CD.`in`(custCds.map { DSL.inline(it) }))
        subConditions.add(RBS_TST_ITEM.TST_REQ_DT.between(startDt, endDt))
        subConditions.add(RBS_TST_ITEM.CLOSING_CD.eq("CLCD_N"))
        subConditions.add(RBS_TST_ITEM.TST_REQ_STAT_CD.ne("RQST_C"))
        tstReqDivCd?.takeIf { it.isNotBlank() }?.let { divCd ->
            if (divCd == "RQDV_PR") {
                subConditions.add(RBS_TST_ITEM.TST_REQ_DIV_CD.eq("RQDV_PR"))
            } else {
                subConditions.add(RBS_TST_ITEM.TST_REQ_DIV_CD.ne("RQDV_PR"))
            }
        }
        crcyCd?.takeIf { it.isNotBlank() }?.let {
            subConditions.add(RBS_TST_ITEM.CRCY_CD.eq(it))
        }

        val subquery = dslContext.select(RBS_TST_ITEM.TST_ITEM_ID)
            .from(RBS_TST_ITEM)
            .innerJoin(RBS_PATIENT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .where(subConditions)

        // Build the update query
        var updateBuilder = dslContext.update(RBS_TST_ITEM)
            .set(RBS_TST_ITEM.CLOSING_CD, "CLCD_Y")
            .set(RBS_TST_ITEM.CLOSING_DTIME, now)
            .set(RBS_TST_ITEM.CLOSING_SUPVAL, DSL.round(RBS_TST_ITEM.SUPVAL.mul(exchangeRate)).coerce(RBS_TST_ITEM.CLOSING_SUPVAL))
            .set(RBS_TST_ITEM.CLOSING_ADDTAX, DSL.round(RBS_TST_ITEM.ADDTAX.mul(exchangeRate)).coerce(RBS_TST_ITEM.CLOSING_ADDTAX))
            .set(RBS_TST_ITEM.CLOSING_DEMAND_CHARGE, DSL.round(RBS_TST_ITEM.DEMAND_CHARGE.mul(exchangeRate)).coerce(RBS_TST_ITEM.CLOSING_DEMAND_CHARGE))
            .set(RBS_TST_ITEM.EXRT_ID, exrtId)
            .set(RBS_TST_ITEM.EXRT_PRICE, exchangeRate)
            .set(RBS_TST_ITEM.CLOSING_USER, closingUser)
            .set(RBS_TST_ITEM.UPDATER, closingUser)
            .set(RBS_TST_ITEM.UPDATE_DTIME, now)

        // Set optional fields
        if (exrtId != null) {
            updateBuilder = updateBuilder.set(RBS_TST_ITEM.EXRT_ID, exrtId)
        }
        if (closingMemo != null) {
            updateBuilder = updateBuilder.set(RBS_TST_ITEM.CLOSING_MEMO, closingMemo)
        }

        val query = updateBuilder
            .where(RBS_TST_ITEM.TST_ITEM_ID.`in`(subquery))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v ->
            sql = if (v == null) {
                sql.bindNull(i, Any::class.java)
            } else {
                sql.bind(i, v)
            }
        }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun findRecentlyClosedItems(
        custCds: List<String>,
        startDt: LocalDate,
        endDt: LocalDate,
        closingUser: String,
        since: LocalDateTime
    ): List<TstItemInfo> {
        if (custCds.isEmpty()) return emptyList()

        val conditions = listOf(
            RBS_PATIENT.CUST_CD.`in`(custCds.map { DSL.inline(it) }),
            RBS_TST_ITEM.TST_REQ_DT.between(startDt, endDt),
            RBS_TST_ITEM.CLOSING_CD.eq("CLCD_Y"),
            RBS_TST_ITEM.CLOSING_USER.eq(closingUser),
            RBS_TST_ITEM.CLOSING_DTIME.ge(since)
        )

        val query = dslContext.select(
            RBS_TST_ITEM.asterisk(),
            BTS_ITEM.TST_NM.`as`("tst_nm"),
            BBS_SPCM.SPCM_NM.`as`("spcm_nm")
        )
            .from(RBS_TST_ITEM)
            .join(RBS_PATIENT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .join(BTS_ITEM).on(RBS_TST_ITEM.TST_CD.eq(BTS_ITEM.TST_CD))
            .leftJoin(BBS_SPCM).on(RBS_TST_ITEM.SPCM_CD.eq(BBS_SPCM.SPCM_CD))
            .where(conditions)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTstItemInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun bulkReleaseClosingInfo(
        custCds: List<String>,
        startDt: LocalDate,
        endDt: LocalDate,
        updater: String,
        tstReqDivCd: String?,
        crcyCd: String?,
    ): Int {
        if (custCds.isEmpty()) return 0

        val now = LocalDateTime.now()

        // Subquery conditions 리스트로 먼저 모은 후 한 번에 쿼리 생성 (SelectConditionStep 재할당 방지)
        val subConditions = mutableListOf<org.jooq.Condition>()
        subConditions.add(RBS_PATIENT.CUST_CD.`in`(custCds.map { DSL.inline(it) }))
        subConditions.add(RBS_TST_ITEM.TST_REQ_DT.between(startDt, endDt))
        subConditions.add(RBS_TST_ITEM.CLOSING_CD.eq("CLCD_Y"))
        subConditions.add(RBS_TST_ITEM.TST_REQ_STAT_CD.ne("RQST_C"))
        tstReqDivCd?.takeIf { it.isNotBlank() }?.let { divCd ->
            if (divCd == "RQDV_PR") {
                subConditions.add(RBS_TST_ITEM.TST_REQ_DIV_CD.eq("RQDV_PR"))
            } else {
                subConditions.add(RBS_TST_ITEM.TST_REQ_DIV_CD.ne("RQDV_PR"))
            }
        }
        crcyCd?.takeIf { it.isNotBlank() }?.let {
            subConditions.add(RBS_TST_ITEM.CRCY_CD.eq(it))
        }

        val subquery = dslContext.select(RBS_TST_ITEM.TST_ITEM_ID)
            .from(RBS_TST_ITEM)
            .innerJoin(RBS_PATIENT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .where(subConditions)

        // Build the update query - reset closing fields
        val query = dslContext.update(RBS_TST_ITEM)
            .set(RBS_TST_ITEM.CLOSING_CD, "CLCD_N")
            .setNull(RBS_TST_ITEM.CLOSING_DTIME)
            .setNull(RBS_TST_ITEM.CLOSING_SUPVAL)
            .setNull(RBS_TST_ITEM.CLOSING_ADDTAX)
            .setNull(RBS_TST_ITEM.CLOSING_DEMAND_CHARGE)
            .setNull(RBS_TST_ITEM.CLOSING_USER)
            .setNull(RBS_TST_ITEM.EXRT_ID)
            .setNull(RBS_TST_ITEM.EXRT_PRICE)
            .setNull(RBS_TST_ITEM.CLOSING_MEMO)
            .set(RBS_TST_ITEM.UPDATER, updater)
            .set(RBS_TST_ITEM.UPDATE_DTIME, now)
            .where(RBS_TST_ITEM.TST_ITEM_ID.`in`(subquery))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v ->
            sql = if (v == null) {
                sql.bindNull(i, Any::class.java)
            } else {
                sql.bind(i, v)
            }
        }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun findRecentlyReleasedItems(
        custCds: List<String>,
        startDt: LocalDate,
        endDt: LocalDate,
        updater: String,
        since: LocalDateTime
    ): List<TstItemInfo> {
        if (custCds.isEmpty()) return emptyList()

        val conditions = listOf(
            RBS_PATIENT.CUST_CD.`in`(custCds.map { DSL.inline(it) }),
            RBS_TST_ITEM.TST_REQ_DT.between(startDt, endDt),
            RBS_TST_ITEM.CLOSING_CD.eq("CLCD_N"),
            RBS_TST_ITEM.UPDATER.eq(updater),
            RBS_TST_ITEM.UPDATE_DTIME.ge(since)
        )

        val query = dslContext.select(
            RBS_TST_ITEM.asterisk(),
            BTS_ITEM.TST_NM.`as`("tst_nm"),
            BBS_SPCM.SPCM_NM.`as`("spcm_nm")
        )
            .from(RBS_TST_ITEM)
            .join(RBS_PATIENT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .join(BTS_ITEM).on(RBS_TST_ITEM.TST_CD.eq(BTS_ITEM.TST_CD))
            .leftJoin(BBS_SPCM).on(RBS_TST_ITEM.SPCM_CD.eq(BBS_SPCM.SPCM_CD))
            .where(conditions)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTstItemInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun updateForExamTestApproval(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        demandCharge: BigDecimal,
        supval: BigDecimal,
        addtax: BigDecimal,
        updater: String
    ): Int {
        val now = LocalDateTime.now()

        val query = dslContext.update(RBS_TST_ITEM)
            .set(RBS_TST_ITEM.TST_REQ_DIV_CD, "RQDV_NC")  // 시검
            .set(RBS_TST_ITEM.DEMAND_CHARGE, demandCharge)
            .set(RBS_TST_ITEM.SUPVAL, supval)
            .set(RBS_TST_ITEM.ADDTAX, addtax)
            .set(RBS_TST_ITEM.DEMAND_PRICE_UPDATE_YN, true)
            .set(RBS_TST_ITEM.DEMAND_PRICE_UPDATE_DTIME, now)
            .set(RBS_TST_ITEM.UPDATER, updater)
            .set(RBS_TST_ITEM.UPDATE_DTIME, now)
            .where(RBS_TST_ITEM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_TST_ITEM.TST_REQ_NO.eq(tstReqNo))
            .and(RBS_TST_ITEM.TST_CD.eq(tstCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun updateForCancelApproval(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        demandCharge: BigDecimal,
        supval: BigDecimal,
        addtax: BigDecimal,
        updater: String
    ): Int {
        val now = LocalDateTime.now()

        val query = dslContext.update(RBS_TST_ITEM)
            .set(RBS_TST_ITEM.TST_REQ_STAT_CD, "RQST_C")  // 취소
            .set(RBS_TST_ITEM.LIMS_APPLY_CD, "LACD_DRAFT")  // LIMS 전송 대기
            .set(RBS_TST_ITEM.LIMS_APPLY_DTIME, null as LocalDateTime?)  // LIMS 전송일시 초기화
            .set(RBS_TST_ITEM.DEMAND_CHARGE, demandCharge)
            .set(RBS_TST_ITEM.SUPVAL, supval)
            .set(RBS_TST_ITEM.ADDTAX, addtax)
            .set(RBS_TST_ITEM.DEMAND_PRICE_UPDATE_YN, true)
            .set(RBS_TST_ITEM.DEMAND_PRICE_UPDATE_DTIME, now)
            .set(RBS_TST_ITEM.UPDATER, updater)
            .set(RBS_TST_ITEM.UPDATE_DTIME, now)
            .where(RBS_TST_ITEM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_TST_ITEM.TST_REQ_NO.eq(tstReqNo))
            .and(RBS_TST_ITEM.TST_CD.eq(tstCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    // --- LIMS 상태 조회/변경 (Inner API) ---

    override suspend fun findTstItemStatusByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): TstItemStatusResponse? {
        val query = dslContext.select(RBS_TST_ITEM.TST_REQ_STAT_CD, RBS_TST_ITEM.CLOSING_CD)
            .from(RBS_TST_ITEM)
            .where(RBS_TST_ITEM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_TST_ITEM.TST_REQ_NO.eq(tstReqNo))
            .and(RBS_TST_ITEM.TST_CD.eq(tstCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ ->
                TstItemStatusResponse(
                    tstReqStatCd = row.get("tst_req_stat_cd", String::class.java),
                    closingCd = row.get("closing_cd", String::class.java)
                )
            }
            .one()
            .awaitSingleOrNull()
    }

    override suspend fun updateTstItemStatusByKey(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        statusCd: String,
        updater: String
    ): Int {
        val now = LocalDateTime.now()

        val query = dslContext.update(RBS_TST_ITEM)
            .set(RBS_TST_ITEM.TST_REQ_STAT_CD, statusCd)
            .set(RBS_TST_ITEM.UPDATER, updater)
            .set(RBS_TST_ITEM.UPDATE_DTIME, now)
            .where(RBS_TST_ITEM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_TST_ITEM.TST_REQ_NO.eq(tstReqNo))
            .and(RBS_TST_ITEM.TST_CD.eq(tstCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }
    override suspend fun updateTstItemTatByKey(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        tat: LocalDate,
        updater: String
    ): Int {
        val now = LocalDateTime.now()

        val query = dslContext.update(RBS_TST_ITEM)
            .set(RBS_TST_ITEM.LIMS_TAT_DT, tat)
            .set(RBS_TST_ITEM.UPDATER, updater)
            .set(RBS_TST_ITEM.UPDATE_DTIME, now)
            .where(RBS_TST_ITEM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_TST_ITEM.TST_REQ_NO.eq(tstReqNo))
            .and(RBS_TST_ITEM.TST_CD.eq(tstCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun findTstItemByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): TstItemInfo? {
        val query = dslContext.select(
            RBS_TST_ITEM.asterisk(),
            BTS_ITEM.TST_NM.`as`("tst_nm"),
            BBS_SPCM.SPCM_NM.`as`("spcm_nm")
        )
            .from(RBS_TST_ITEM)
            .innerJoin(BTS_ITEM).on(RBS_TST_ITEM.TST_CD.eq(BTS_ITEM.TST_CD))
            .leftJoin(BBS_SPCM).on(RBS_TST_ITEM.SPCM_CD.eq(BBS_SPCM.SPCM_CD))
            .where(RBS_TST_ITEM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_TST_ITEM.TST_REQ_NO.eq(tstReqNo))
            .and(RBS_TST_ITEM.TST_CD.eq(tstCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTstItemInfo() }
            .one()
            .awaitSingleOrNull()
    }

    // --- LIMS 배치 전송 (Inner API for data-coll-service) ---

    override fun findLimsDraftItems(tstReqDt: LocalDate?): Flow<LimsDraftItemInfo> {
        val query = dslContext.select(
            RBS_TST_ITEM.TST_ITEM_ID,
            RBS_TST_ITEM.TST_REQ_DT,
            RBS_TST_ITEM.TST_REQ_NO,
            RBS_TST_ITEM.TST_CD,
            RBS_TST_ITEM.TST_REQ_STAT_CD,
            RBS_TST_ITEM.LIMS_TAT_DT,
            BTS_ITEM.TST_NM,
            BBS_SPCM.SPCM_NM.`as`("spcm_nm"),
            RBS_PATIENT.CUST_CD,
            RBS_PATIENT.DIRECT_ACCT_CD,
            RBS_PATIENT.DIRECT_ACCT_BAR,
            RBS_PATIENT.PAT_NM,
            RBS_PATIENT.PAT_GENDER_CD,
            RBS_PATIENT.PAT_BDAY,
            RBS_PATIENT.PAT_AGE,
            RBS_PATIENT.HOSP_CHART_NO,
            RBS_PATIENT.MEDI_SBJT_NM,
            RBS_PATIENT.DR_NM,
            RBS_PATIENT.SIK_ROOM,
            RBS_SPCM.SPCM_TAKE_DT,
            RBS_PATIENT.REMARK,
            RBS_PATIENT.MEMO,
            DSL.field(
                "(SELECT COALESCE(json_agg(json_build_object('refCd', ri.ref_cd, 'refCont', ri.ref_cont))::text, '[]')" +
                    " FROM tst_scm.rbs_ref_item ri" +
                    " WHERE ri.tst_req_dt = tst_scm.rbs_tst_item.tst_req_dt" +
                    " AND ri.tst_req_no = tst_scm.rbs_tst_item.tst_req_no)",
                String::class.java
            ).`as`("ref_items_json")
        )
            .from(RBS_TST_ITEM)
            .innerJoin(RBS_PATIENT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .innerJoin(BTS_ITEM).on(RBS_TST_ITEM.TST_CD.eq(BTS_ITEM.TST_CD))
            .leftJoin(BBS_SPCM).on(RBS_TST_ITEM.SPCM_CD.eq(BBS_SPCM.SPCM_CD))
            .leftJoin(RBS_SPCM).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_SPCM.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_SPCM.TST_REQ_NO))
                    .and(RBS_TST_ITEM.SPCM_CD.eq(RBS_SPCM.SPCM_CD))
            )
            .where(
                RBS_TST_ITEM.LIMS_APPLY_CD.eq("LACD_DRAFT")
                    .and(RBS_TST_ITEM.TST_REQ_STAT_CD.`in`("RQST_S", "RQST_C"))
                    .let { cond -> if (tstReqDt != null) cond.and(RBS_TST_ITEM.TST_REQ_DT.eq(tstReqDt)) else cond }
            )
            .orderBy(
                RBS_TST_ITEM.TST_CD.asc(),
                RBS_TST_ITEM.TST_REQ_DT.asc(),
                RBS_TST_ITEM.TST_REQ_NO.asc()
            )

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .fetch()
            .all()
            .map { row -> row.toLimsDraftItemInfo() }
            .asFlow()
    }

    override fun findLimsDraftItemsByIds(tstItemIds: List<String>): Flow<LimsDraftItemInfo> {
        if (tstItemIds.isEmpty()) return kotlinx.coroutines.flow.emptyFlow()

        val query = dslContext.select(
            RBS_TST_ITEM.TST_ITEM_ID,
            RBS_TST_ITEM.TST_REQ_DT,
            RBS_TST_ITEM.TST_REQ_NO,
            RBS_TST_ITEM.TST_CD,
            RBS_TST_ITEM.TST_REQ_STAT_CD,
            RBS_TST_ITEM.LIMS_TAT_DT,
            BTS_ITEM.TST_NM,
            BBS_SPCM.SPCM_NM.`as`("spcm_nm"),
            RBS_PATIENT.CUST_CD,
            RBS_PATIENT.DIRECT_ACCT_CD,
            RBS_PATIENT.DIRECT_ACCT_BAR,
            RBS_PATIENT.PAT_NM,
            RBS_PATIENT.PAT_GENDER_CD,
            RBS_PATIENT.PAT_BDAY,
            RBS_PATIENT.PAT_AGE,
            RBS_PATIENT.HOSP_CHART_NO,
            RBS_PATIENT.MEDI_SBJT_NM,
            RBS_PATIENT.DR_NM,
            RBS_PATIENT.SIK_ROOM,
            RBS_SPCM.SPCM_TAKE_DT,
            RBS_PATIENT.REMARK,
            RBS_PATIENT.MEMO,
            DSL.field(
                "(SELECT COALESCE(json_agg(json_build_object('refCd', ri.ref_cd, 'refCont', ri.ref_cont))::text, '[]')" +
                    " FROM tst_scm.rbs_ref_item ri" +
                    " WHERE ri.tst_req_dt = tst_scm.rbs_tst_item.tst_req_dt" +
                    " AND ri.tst_req_no = tst_scm.rbs_tst_item.tst_req_no)",
                String::class.java
            ).`as`("ref_items_json")
        )
            .from(RBS_TST_ITEM)
            .innerJoin(RBS_PATIENT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .innerJoin(BTS_ITEM).on(RBS_TST_ITEM.TST_CD.eq(BTS_ITEM.TST_CD))
            .leftJoin(BBS_SPCM).on(RBS_TST_ITEM.SPCM_CD.eq(BBS_SPCM.SPCM_CD))
            .leftJoin(RBS_SPCM).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_SPCM.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_SPCM.TST_REQ_NO))
                    .and(RBS_TST_ITEM.SPCM_CD.eq(RBS_SPCM.SPCM_CD))
            )
            .where(RBS_TST_ITEM.TST_ITEM_ID.`in`(tstItemIds))
            .orderBy(
                RBS_TST_ITEM.TST_CD.asc(),
                RBS_TST_ITEM.TST_REQ_DT.asc(),
                RBS_TST_ITEM.TST_REQ_NO.asc()
            )

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .fetch()
            .all()
            .map { row -> row.toLimsDraftItemInfo() }
            .asFlow()
    }

    override suspend fun bulkUpdateLimsApplyCd(command: LimsApplyBulkCommand, updater: String): Int {
        if (command.updates.isEmpty()) return 0

        val now = LocalDateTime.now()
        var totalUpdated = 0

        // limsApplyCd 값으로 그룹핑하여 IN 절 bulk update
        val grouped = command.updates.groupBy { it.limsApplyCd }

        for ((applyCd, items) in grouped) {
            val ids = items.map { it.tstItemId }
            val query = dslContext.update(RBS_TST_ITEM)
                .set(RBS_TST_ITEM.LIMS_APPLY_CD, applyCd)
                .set(RBS_TST_ITEM.LIMS_APPLY_DTIME, now)
                .set(RBS_TST_ITEM.UPDATER, updater)
                .set(RBS_TST_ITEM.UPDATE_DTIME, now)
                .where(RBS_TST_ITEM.TST_ITEM_ID.`in`(ids))

            var sql = databaseClient.sql(query.sql)
            query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

            totalUpdated += sql.fetch().rowsUpdated().awaitSingle().toInt()
        }

        return totalUpdated
    }

    override suspend fun updateClosingMemoByTstItemId(tstItemId: String, closingMemo: String?, updater: String): Int {
        val now = LocalDateTime.now()
        val query = if (closingMemo != null) {
            dslContext.update(RBS_TST_ITEM)
                .set(RBS_TST_ITEM.CLOSING_MEMO, closingMemo)
                .set(RBS_TST_ITEM.UPDATER, updater)
                .set(RBS_TST_ITEM.UPDATE_DTIME, now)
                .where(RBS_TST_ITEM.TST_ITEM_ID.eq(tstItemId))
        } else {
            dslContext.update(RBS_TST_ITEM)
                .set(RBS_TST_ITEM.CLOSING_MEMO, DSL.inline(null as String?))
                .set(RBS_TST_ITEM.UPDATER, updater)
                .set(RBS_TST_ITEM.UPDATE_DTIME, now)
                .where(RBS_TST_ITEM.TST_ITEM_ID.eq(tstItemId))
        }
        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }
        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    // --- ExternalRequest 조회용 (rbs_tst_item + rbs_patient + bts_item JOIN) ---

    private fun patientJoinSelect() = dslContext.select(
        RBS_TST_ITEM.TST_ITEM_ID,
        RBS_TST_ITEM.TST_REQ_DT,
        RBS_TST_ITEM.TST_REQ_NO,
        RBS_TST_ITEM.TST_CD,
        BTS_ITEM.TST_NM.`as`("tst_nm"),
        RBS_TST_ITEM.CREATE_DTIME,
        RBS_PATIENT.CUST_CD,
        RBS_PATIENT.DIRECT_ACCT_CD,
        RBS_PATIENT.PAT_NM,
        RBS_PATIENT.PAT_GENDER_CD,
        RBS_PATIENT.PAT_BDAY,
        RBS_PATIENT.PAT_AGE,
        RBS_PATIENT.HOSP_CHART_NO,
        RBS_PATIENT.MEDI_SBJT_NM,
        RBS_PATIENT.DR_NM,
        RBS_PATIENT.SIK_ROOM,
        RBS_PATIENT.MEMO,
        RBS_PATIENT.SPCM_TAKE_DT,
        RBS_PATIENT.SPCM_CNT
    )
        .from(RBS_TST_ITEM)
        .innerJoin(RBS_PATIENT).on(
            RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
        )
        .innerJoin(BTS_ITEM).on(RBS_TST_ITEM.TST_CD.eq(BTS_ITEM.TST_CD))

    override suspend fun findWithPatientByTstCdAndTstReqNo(custCd: String, tstCd: String, tstReqDt: LocalDate, tstReqNo: Long): TstItemWithPatientInfo? {
        val query = patientJoinSelect()
            .where(RBS_TST_ITEM.TST_CD.eq(tstCd))
                .and(RBS_TST_ITEM.TST_REQ_NO.eq(tstReqNo)
                .and(RBS_TST_ITEM.TST_REQ_DT.eq(tstReqDt))
                .and(RBS_TST_ITEM.CREATOR.eq(custCd)))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTstItemWithPatientInfo() }
            .one()
            .awaitSingleOrNull()
    }

    override suspend fun findWithPatientByCustCdAndTstCdAndTstReqNo(
        custCd: String,
        tstCd: String,
        tstReqDt: LocalDate,
        tstReqNo: Long
    ): TstItemListInfo? {
        val query = dslContext.select(
            RBS_TST_ITEM.TST_ITEM_ID,
            RBS_TST_ITEM.TST_REQ_DIV_CD.`as`("req_div_cd"),
            RBS_TST_ITEM.TST_REQ_STAT_CD.`as`("req_stat_cd"),
            RBS_TST_ITEM.TST_REQ_DT,
            RBS_TST_ITEM.TST_REQ_NO,
            RBS_PATIENT.CUST_CD,
            RBS_PATIENT.DIRECT_ACCT_CD,
            RBS_PATIENT.PAT_NM,
            RBS_TST_ITEM.TST_CD,
            BTS_ITEM.TST_NM,
            RBS_TST_ITEM.STND_PRICE,
            RBS_TST_ITEM.DEMAND_CHARGE,
            RBS_TST_ITEM.SUPVAL,
            RBS_TST_ITEM.ADDTAX,
            RBS_AMT_CHG.AFTER_CHANGE_PRICE.`as`("changed_price"),
            RBS_TST_ITEM.CHARGE_CHANGE_CD,
            RBS_PATIENT.MEMO,
            RBS_AMT_CHG.APPR_LVL_CD.`as`("appr_step"),
            RBS_AMT_CHG.APPR_SUBMS_DTIME.`as`("appr_dtime"),
            RBS_AMT_CHG.LAST_APPR_STAT_CD.`as`("appr_stat_cd"),
            RBS_TST_ITEM.CREATOR,
            RBS_TST_ITEM.CREATE_DTIME
        )
            .from(RBS_TST_ITEM)
            .innerJoin(RBS_PATIENT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .innerJoin(BTS_ITEM).on(RBS_TST_ITEM.TST_CD.eq(BTS_ITEM.TST_CD))
            .leftOuterJoin(RBS_AMT_CHG).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_AMT_CHG.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_AMT_CHG.TST_REQ_NO))
                    .and(RBS_TST_ITEM.TST_CD.eq(RBS_AMT_CHG.TST_CD))
            )
            .where(RBS_PATIENT.CUST_CD.eq(custCd))
            .and(RBS_TST_ITEM.TST_CD.eq(tstCd))
            .and(RBS_TST_ITEM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_TST_ITEM.TST_REQ_NO.eq(tstReqNo))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTstItemListInfo() }
            .one()
            .awaitSingleOrNull()
    }

    override suspend fun findWithPatientByApiSearchParam(searchParam: ApiRequestSearchParam): List<TstItemWithPatientInfo> {
        val conditions = mutableListOf<Condition>()

        searchParam.sample?.serial?.takeIf { it.isNotBlank() }?.let { serial ->
            if (serial.length == 15) {
                runCatching {
                    val tstReqDt = LocalDate.parse(serial.substring(0, 8), DateTimeFormatter.ofPattern("yyyyMMdd"))
                    val tstReqNo = serial.substring(8).toLong()
                    conditions.add(RBS_TST_ITEM.TST_REQ_DT.eq(tstReqDt))
                    conditions.add(RBS_TST_ITEM.TST_REQ_NO.eq(tstReqNo))
                }
            } else {
                conditions.add(RBS_TST_ITEM.TST_REQ_DT.between(searchParam.requestDataFrom, searchParam.requestDataTo))
                val processedSerial = if (serial.length > 8) serial.substring(8) else serial
                runCatching { processedSerial.toLong() }.getOrNull()?.let { no ->
                    conditions.add(RBS_TST_ITEM.TST_REQ_NO.eq(no))
                }
            }
        } ?: conditions.add(RBS_TST_ITEM.TST_REQ_DT.between(searchParam.requestDataFrom, searchParam.requestDataTo))
        searchParam.service?.serial?.takeIf { it.isNotBlank() }?.let { conditions.add(RBS_TST_ITEM.TST_CD.eq(it)) }
        searchParam.organization?.serial?.takeIf { it.isNotBlank() }?.let { conditions.add(RBS_PATIENT.CUST_CD.eq("L0$it")) }
        searchParam.patient?.serial?.takeIf { it.isNotBlank() }?.let { conditions.add(RBS_PATIENT.HOSP_CHART_NO.eq(it)) }
        searchParam.patient?.name?.takeIf { it.isNotBlank() }?.let { conditions.add(RBS_PATIENT.PAT_NM.likeIgnoreCase("%$it%")) }
        searchParam.custCd?.takeIf { it.isNotBlank() }?.let { conditions.add(RBS_PATIENT.DIRECT_ACCT_CD.eq(it)) }

        val query = patientJoinSelect()
            .where(conditions)
            .orderBy(RBS_TST_ITEM.TST_REQ_DT.desc(), RBS_TST_ITEM.TST_REQ_NO.desc(), RBS_TST_ITEM.TST_CD.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTstItemWithPatientInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun bulkUpdateRetstStatus(tstItemIds: List<String>, updater: String): Int {
        if (tstItemIds.isEmpty()) return 0

        val now = LocalDateTime.now()
        val query = dslContext.update(RBS_TST_ITEM)
            .set(RBS_TST_ITEM.TST_REQ_STAT_CD, "RQST_R")
            .set(RBS_TST_ITEM.RETST_NUM, RBS_TST_ITEM.RETST_NUM.plus(1))
            .set(RBS_TST_ITEM.UPDATER, updater)
            .set(RBS_TST_ITEM.UPDATE_DTIME, now)
            .where(RBS_TST_ITEM.TST_ITEM_ID.`in`(tstItemIds))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun bulkUpdateLimsApplyCd(tstReqDt: LocalDate, tstReqNo: Long, limsApplyCd: String, updater: String): Int {
        val query = dslContext.update(RBS_TST_ITEM)
            .set(RBS_TST_ITEM.LIMS_APPLY_CD, limsApplyCd)
            .set(RBS_TST_ITEM.LIMS_APPLY_DTIME, DSL.currentLocalDateTime())
            .set(RBS_TST_ITEM.UPDATER, updater)
            .set(RBS_TST_ITEM.UPDATE_DTIME, DSL.currentLocalDateTime())
            .where(
                RBS_TST_ITEM.TST_REQ_DT.eq(tstReqDt)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(tstReqNo))
                    .and(RBS_TST_ITEM.TST_REQ_STAT_CD.ne("RQST_C"))
            )

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun countByExrtId(exrtId: Long): Int {
        val query = dslContext
            .selectCount()
            .from(RBS_TST_ITEM)
            .where(RBS_TST_ITEM.EXRT_ID.eq(exrtId))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.get(0, Int::class.java)!! }
            .one()
            .awaitSingle()
    }

    override suspend fun countChargeMismatchItems(
        custCd: String,
        tstCd: String,
        startDt: LocalDate,
        endDt: LocalDate,
        currentCharge: BigDecimal
    ): Int {
        val query = dslContext
            .selectCount()
            .from(RBS_TST_ITEM)
            .innerJoin(RBS_PATIENT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .where(RBS_PATIENT.CUST_CD.eq(custCd))
            .and(RBS_TST_ITEM.TST_CD.eq(tstCd))
            .and(RBS_TST_ITEM.TST_REQ_DT.between(startDt, endDt))
            .and(RBS_TST_ITEM.CLOSING_CD.eq("CLCD_N"))
            .and(RBS_TST_ITEM.TST_REQ_STAT_CD.ne("RQST_C"))
            .and(RBS_TST_ITEM.DEMAND_PRICE_UPDATE_YN.eq(false))
            .and(RBS_TST_ITEM.DEMAND_CHARGE.ne(currentCharge))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.get(0, Int::class.java)!! }
            .one()
            .awaitSingle()
    }

    override suspend fun findChargeMismatchCandidates(
        searchParam: ChargeMismatchSearchParam
    ): List<ChargeMismatchCandidateInfo> {
        var conditions: Condition = RBS_TST_ITEM.TST_REQ_DT.between(searchParam.startDt, searchParam.endDt)
            .and(RBS_TST_ITEM.CLOSING_CD.eq("CLCD_N"))
            .and(RBS_TST_ITEM.TST_REQ_STAT_CD.ne("RQST_C"))
            .and(RBS_TST_ITEM.DEMAND_PRICE_UPDATE_YN.eq(false))

        if (!searchParam.custCd.isNullOrBlank()) {
            conditions = conditions.and(RBS_PATIENT.CUST_CD.eq(searchParam.custCd))
        }

        val query = dslContext
            .select(
                RBS_TST_ITEM.TST_ITEM_ID,
                RBS_TST_ITEM.TST_REQ_DT,
                RBS_TST_ITEM.TST_REQ_NO,
                RBS_TST_ITEM.TST_CD,
                BTS_ITEM.TST_NM,
                RBS_PATIENT.CUST_CD,
                RBS_TST_ITEM.DEMAND_CHARGE,
                RBS_TST_ITEM.SUPVAL,
                RBS_TST_ITEM.ADDTAX
            )
            .from(RBS_TST_ITEM)
            .innerJoin(RBS_PATIENT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .innerJoin(BTS_ITEM).on(RBS_TST_ITEM.TST_CD.eq(BTS_ITEM.TST_CD))
            .where(conditions)
            .orderBy(RBS_TST_ITEM.TST_REQ_DT, RBS_TST_ITEM.TST_REQ_NO)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toChargeMismatchCandidateInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun bulkUpdateDemandCharges(
        items: List<ChargeRecalcItem>,
        updater: String
    ): Int {
        if (items.isEmpty()) return 0

        val now = LocalDateTime.now()
        var totalUpdated = 0

        for (item in items) {
            val query = dslContext.update(RBS_TST_ITEM)
                .set(RBS_TST_ITEM.DEMAND_CHARGE, item.demandCharge)
                .set(RBS_TST_ITEM.SUPVAL, item.supval)
                .set(RBS_TST_ITEM.ADDTAX, item.addtax)
                .set(RBS_TST_ITEM.DEMAND_PRICE_UPDATE_YN, true)
                .set(RBS_TST_ITEM.DEMAND_PRICE_UPDATE_DTIME, now)
                .set(RBS_TST_ITEM.UPDATER, updater)
                .set(RBS_TST_ITEM.UPDATE_DTIME, now)
                .where(RBS_TST_ITEM.TST_ITEM_ID.eq(item.tstItemId))

            var sql = databaseClient.sql(query.sql)
            query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

            totalUpdated += sql.fetch().rowsUpdated().awaitSingle().toInt()
        }

        return totalUpdated
    }
}
