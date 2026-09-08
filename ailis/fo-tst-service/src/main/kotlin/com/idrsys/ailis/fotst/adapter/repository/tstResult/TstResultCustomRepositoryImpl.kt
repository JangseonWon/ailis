package com.idrsys.ailis.fotst.adapter.repository.tstResult

import com.idrsys.ailis.fotst.adapter.persistence.mapper.toTstResultCsvItem
import com.idrsys.ailis.fotst.adapter.persistence.mapper.toTstResultListInfo
import com.idrsys.ailis.fotst.adapter.persistence.mapper.toTstResultMasterItem
import com.idrsys.ailis.fotst.adapter.persistence.mapper.toTstResultPatientDetail
import com.idrsys.ailis.fotst.adapter.persistence.mapper.toTstResultSubRstItem
import com.idrsys.ailis.fotst.adapter.persistence.mapper.toTstResultTstItemOption
import com.idrsys.ailis.fotst.application.dto.query.FileNmPatternRecord
import com.idrsys.ailis.fotst.application.dto.query.TstResultCsvItem
import com.idrsys.ailis.fotst.application.dto.query.TstResultListInfo
import com.idrsys.ailis.fotst.application.dto.query.TstResultMasterItem
import com.idrsys.ailis.fotst.application.dto.query.TstResultPatientDetail
import com.idrsys.ailis.fotst.application.dto.query.TstResultSubRstItem
import com.idrsys.ailis.fotst.application.dto.query.TstResultTstItemOption
import com.idrsys.ailis.fotst.application.dto.request.tstResult.TstResultSearchParam
import com.idrsys.ailis.fotst.application.required.repository.tstResult.TstResultCustomRepository
import com.idrsys.ailis.fotst.generated.jooq.tables.BtsItem.BTS_ITEM
import com.idrsys.ailis.fotst.generated.jooq.tables.RbsPatient.RBS_PATIENT
import com.idrsys.ailis.fotst.generated.jooq.tables.TbsFileNmPattern.TBS_FILE_NM_PATTERN
import com.idrsys.ailis.fotst.generated.jooq.tables.TbsTstReport.TBS_TST_REPORT
import com.idrsys.ailis.fotst.generated.jooq.tables.TbsTstSubRst.TBS_TST_SUB_RST
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.Query
import org.jooq.SelectLimitStep
import org.jooq.SortField
import org.jooq.impl.DSL
import org.springframework.data.domain.Pageable
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.time.LocalDateTime

@Repository
class TstResultCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient,
) : TstResultCustomRepository {

    private val joinCondition = TBS_TST_REPORT.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
        .and(TBS_TST_REPORT.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))

    override suspend fun count(param: TstResultSearchParam): Long {
        val conditions = buildConditions(param)

        val subQuery = dslContext
            .select(TBS_TST_REPORT.TST_REQ_DT, TBS_TST_REPORT.TST_REQ_NO)
            .from(TBS_TST_REPORT)
            .join(RBS_PATIENT).on(joinCondition)
            .where(conditions)
            .groupBy(TBS_TST_REPORT.TST_REQ_DT, TBS_TST_REPORT.TST_REQ_NO)
            .asTable("sub")

        val query = dslContext.selectCount().from(subQuery)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, java.lang.Long::class.java)!!.toLong() }
            .one()
            .awaitSingle()
    }

    override suspend fun findList(param: TstResultSearchParam, pageable: Pageable): List<TstResultListInfo> {
        val conditions = buildConditions(param)

        val inner = dslContext
            .select(
                TBS_TST_REPORT.TST_REQ_DT.`as`("tst_req_dt"),
                TBS_TST_REPORT.TST_REQ_NO.`as`("tst_req_no"),
                TBS_TST_REPORT.DELIVERY_YN.`as`("delivery_yn"),
                RBS_PATIENT.PAT_NM.`as`("pat_nm"),
                RBS_PATIENT.PAT_BDAY.`as`("pat_bday"),
                RBS_PATIENT.PAT_GENDER_CD.`as`("pat_gender_cd"),
                RBS_PATIENT.HOSP_CHART_NO.`as`("hosp_chart_no"),
                RBS_PATIENT.MEDI_SBJT_NM.`as`("medi_sbjt_nm"),
                RBS_PATIENT.TST_REQ_STAT_CD.`as`("tst_req_stat_cd"),
                DSL.rowNumber()
                    .over()
                    .partitionBy(TBS_TST_REPORT.TST_REQ_DT, TBS_TST_REPORT.TST_REQ_NO)
                    .orderBy(TBS_TST_REPORT.TST_REQ_DT.desc())
                    .`as`("rn"),
            )
            .from(TBS_TST_REPORT)
            .join(RBS_PATIENT).on(joinCondition)
            .where(conditions)
            .asTable("t")

        val query = dslContext
            .select(
                DSL.field("tst_req_dt"),
                DSL.field("tst_req_no"),
                DSL.field("delivery_yn"),
                DSL.field("pat_nm"),
                DSL.field("pat_bday"),
                DSL.field("pat_gender_cd"),
                DSL.field("hosp_chart_no"),
                DSL.field("medi_sbjt_nm"),
                DSL.field("tst_req_stat_cd"),
            )
            .from(inner)
            .where(DSL.field("rn", Int::class.java).eq(1))
            .orderBy(buildOrderFields(param.sortField, param.sortDir))
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTstResultListInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findPatientDetail(tstReqDt: LocalDate, tstReqNo: Long): TstResultPatientDetail? {
        val query = dslContext
            .select(
                RBS_PATIENT.TST_REQ_DT.`as`("tst_req_dt"),
                RBS_PATIENT.TST_REQ_NO.`as`("tst_req_no"),
                RBS_PATIENT.PAT_NM,
                RBS_PATIENT.PAT_BDAY,
                RBS_PATIENT.HOSP_CHART_NO,
                RBS_PATIENT.MEDI_SBJT_NM,
                RBS_PATIENT.DR_NM,
                RBS_PATIENT.CUST_CD,
                DSL.min(TBS_TST_REPORT.LIMS_RCV_DTIME).`as`("mid_report_dtime"),
                DSL.max(TBS_TST_REPORT.LIMS_RCV_DTIME).`as`("final_report_dtime"),
            )
            .from(RBS_PATIENT)
            .join(TBS_TST_REPORT).on(joinCondition)
            .where(
                RBS_PATIENT.TST_REQ_DT.eq(tstReqDt)
                    .and(RBS_PATIENT.TST_REQ_NO.eq(tstReqNo))
            )
            .groupBy(RBS_PATIENT.PATIENT_ID)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTstResultPatientDetail() }
            .one()
            .awaitSingleOrNull()
    }

    override suspend fun findMasterItems(tstReqDt: LocalDate, tstReqNo: Long): List<TstResultMasterItem> {
        val query = dslContext
            .select(
                TBS_TST_REPORT.TST_CD,
                BTS_ITEM.TST_NM,
                TBS_TST_REPORT.ATCH_GRUP_ID,
            )
            .from(TBS_TST_REPORT)
            .join(BTS_ITEM).on(TBS_TST_REPORT.TST_CD.eq(BTS_ITEM.TST_CD))
            .where(
                TBS_TST_REPORT.TST_REQ_DT.eq(tstReqDt)
                    .and(TBS_TST_REPORT.TST_REQ_NO.eq(tstReqNo))
            )
            .orderBy(TBS_TST_REPORT.TST_CD)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTstResultMasterItem() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findSubResults(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): List<TstResultSubRstItem> {
        val query = dslContext
            .select(
                TBS_TST_SUB_RST.TST_SUB_CD,
                TBS_TST_SUB_RST.TST_RST,
                TBS_TST_SUB_RST.BEFORE_TST_YN,
                TBS_TST_SUB_RST.BEFORE_TST_DT,
                TBS_TST_SUB_RST.BEFORE_TST_RST,
            )
            .from(TBS_TST_SUB_RST)
            .where(
                TBS_TST_SUB_RST.TST_REQ_DT.eq(tstReqDt),
                TBS_TST_SUB_RST.TST_REQ_NO.eq(tstReqNo),
                TBS_TST_SUB_RST.TST_CD.eq(tstCd),
            )
            .orderBy(TBS_TST_SUB_RST.TST_SUB_CD)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTstResultSubRstItem() }
            .all()
            .asFlow()
            .toList()
    }

    private fun applyPaging(
        q: SelectLimitStep<out org.jooq.Record>,
        pageable: Pageable,
    ): Query {
        return if (pageable.isUnpaged) q else q.limit(pageable.pageSize).offset(pageable.offset)
    }

    override suspend fun findAllForCsv(param: TstResultSearchParam): List<TstResultCsvItem> {
        val conditions = buildConditions(param)
        val subRstJoinCond = TBS_TST_REPORT.TST_REQ_DT.eq(TBS_TST_SUB_RST.TST_REQ_DT)
            .and(TBS_TST_REPORT.TST_REQ_NO.eq(TBS_TST_SUB_RST.TST_REQ_NO))
            .and(TBS_TST_REPORT.TST_CD.eq(TBS_TST_SUB_RST.TST_CD))

        val query = dslContext
            .select(
                TBS_TST_REPORT.TST_REQ_DT.`as`("tst_req_dt"),
                RBS_PATIENT.HOSP_CHART_NO,
                RBS_PATIENT.MEMO,
                RBS_PATIENT.PAT_NM,
                TBS_TST_REPORT.TST_CD.`as`("tst_cd"),
                RBS_PATIENT.CUST_CD,
                BTS_ITEM.TST_NM,
                TBS_TST_SUB_RST.TST_RST,
            )
            .from(TBS_TST_REPORT)
            .join(RBS_PATIENT).on(joinCondition)
            .join(BTS_ITEM).on(TBS_TST_REPORT.TST_CD.eq(BTS_ITEM.TST_CD))
            .leftJoin(TBS_TST_SUB_RST).on(subRstJoinCond)
            .where(conditions)
            .orderBy(TBS_TST_REPORT.TST_REQ_DT, TBS_TST_REPORT.TST_REQ_NO, TBS_TST_REPORT.TST_CD, TBS_TST_SUB_RST.TST_SUB_CD)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }
        return sql.map { row, _ -> row.toTstResultCsvItem() }.all().asFlow().toList()
    }

    private fun buildOrderFields(sortField: String?, sortDir: String?): List<SortField<*>> {
        val isAsc = sortDir == "asc"
        val colName = when (sortField) {
            "patNm"        -> "pat_nm"
            "hospChartNo"  -> "hosp_chart_no"
            "patBday"      -> "pat_bday"
            "mediSbjtNm"   -> "medi_sbjt_nm"
            "tstReqStatCd" -> "tst_req_stat_cd"
            else           -> "tst_req_dt"
        }
        val primary   = if (isAsc) DSL.field(colName).asc()    else DSL.field(colName).desc()
        val secondary = if (isAsc) DSL.field("tst_req_no").asc() else DSL.field("tst_req_no").desc()
        return listOf(primary, secondary)
    }

    private fun buildConditions(param: TstResultSearchParam): List<Condition> {
        val conds = mutableListOf<Condition>()
        param.tstReqNo?.let { conds += TBS_TST_REPORT.TST_REQ_NO.eq(it) }
        if (param.dateType == "RESULT") {
            param.startDt?.takeIf { it.isNotBlank() }?.let {
                conds += TBS_TST_REPORT.LIMS_RCV_DTIME.ge(LocalDate.parse(it).atStartOfDay())
            }
            param.endDt?.takeIf { it.isNotBlank() }?.let {
                conds += TBS_TST_REPORT.LIMS_RCV_DTIME.le(LocalDate.parse(it).atTime(23, 59, 59))
            }
        } else {
            param.startDt?.takeIf { it.isNotBlank() }?.let {
                conds += TBS_TST_REPORT.TST_REQ_DT.ge(LocalDate.parse(it))
            }
            param.endDt?.takeIf { it.isNotBlank() }?.let {
                conds += TBS_TST_REPORT.TST_REQ_DT.le(LocalDate.parse(it))
            }
        }
        param.directAcctCd?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_PATIENT.DIRECT_ACCT_CD.eq(it)
        }
        param.tstCd?.takeIf { it.isNotBlank() }?.let {
            conds += TBS_TST_REPORT.TST_CD.eq(it)
        }
        param.patNm?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_PATIENT.PAT_NM.containsIgnoreCase(it)
        }
        param.hospChartNo?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_PATIENT.HOSP_CHART_NO.containsIgnoreCase(it)
        }
        param.patBday?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_PATIENT.PAT_BDAY.eq(LocalDate.parse(it))
        }
        param.drNm?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_PATIENT.DR_NM.containsIgnoreCase(it)
        }
        param.mediSbjtNm?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_PATIENT.MEDI_SBJT_NM.containsIgnoreCase(it)
        }
        param.insuCd?.takeIf { it.isNotBlank() }?.let {
            conds += DSL.exists(
                dslContext.selectOne()
                    .from(BTS_ITEM)
                    .where(BTS_ITEM.TST_CD.eq(TBS_TST_REPORT.TST_CD))
                    .and(BTS_ITEM.INSU_CD.containsIgnoreCase(it))
            )
        }
        return conds
    }

    override suspend fun findTstItemOptions(param: TstResultSearchParam): List<TstResultTstItemOption> {
        val conditions = buildConditions(param)

        val query = dslContext
            .selectDistinct(
                TBS_TST_REPORT.TST_CD.`as`("tst_cd"),
                BTS_ITEM.TST_NM.`as`("tst_nm"),
            )
            .from(TBS_TST_REPORT)
            .join(RBS_PATIENT).on(joinCondition)
            .join(BTS_ITEM).on(TBS_TST_REPORT.TST_CD.eq(BTS_ITEM.TST_CD))
            .where(conditions)
            .orderBy(BTS_ITEM.TST_NM)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }
        return sql.map { row, _ -> row.toTstResultTstItemOption() }.all().asFlow().toList()
    }

    override suspend fun findFileNmPatternByCustCd(custCd: String): FileNmPatternRecord? {
        val selectFields = listOf(
            TBS_FILE_NM_PATTERN.PATTERN,
            TBS_FILE_NM_PATTERN.SINGLE_ZIP_PATTERN,
            TBS_FILE_NM_PATTERN.BATCH_ZIP_PATTERN,
        )

        val custQuery = dslContext
            .select(selectFields)
            .from(TBS_FILE_NM_PATTERN)
            .where(TBS_FILE_NM_PATTERN.CUST_CD.eq(custCd))

        var sql = databaseClient.sql(custQuery.sql)
        custQuery.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }
        val custRecord = sql
            .map { row, _ ->
                FileNmPatternRecord(
                    pattern = row.get("pattern", String::class.java),
                    singleZipPattern = row.get("single_zip_pattern", String::class.java),
                    batchZipPattern = row.get("batch_zip_pattern", String::class.java),
                )
            }
            .one()
            .awaitSingleOrNull()

        if (custRecord != null) return custRecord

        val defaultQuery = dslContext
            .select(selectFields)
            .from(TBS_FILE_NM_PATTERN)
            .where(TBS_FILE_NM_PATTERN.CUST_CD.isNull)

        var defaultSql = databaseClient.sql(defaultQuery.sql)
        defaultQuery.bindValues.forEachIndexed { i, v -> defaultSql = defaultSql.bind(i, v) }
        return defaultSql
            .map { row, _ ->
                FileNmPatternRecord(
                    pattern = row.get("pattern", String::class.java),
                    singleZipPattern = row.get("single_zip_pattern", String::class.java),
                    batchZipPattern = row.get("batch_zip_pattern", String::class.java),
                )
            }
            .one()
            .awaitSingleOrNull()
    }
}
