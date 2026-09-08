package com.idrsys.ailis.req.adapter.repository.labsClosing

import com.idrsys.ailis.req.adapter.persistence.mapper.toLabsClosingDetailInfo
import com.idrsys.ailis.req.adapter.persistence.mapper.toLabsClosingSummaryInfo
import com.idrsys.ailis.req.application.dto.query.LabsApiItem
import com.idrsys.ailis.req.application.dto.query.LabsClosingDetailInfo
import com.idrsys.ailis.req.application.dto.query.LabsClosingSummaryInfo
import com.idrsys.ailis.req.application.dto.request.labsClosing.LabsClosingSearchParam
import com.idrsys.ailis.req.application.required.repository.labsClosing.LabsClosingCustomRepository
import com.idrsys.ailis.req.generated.jooq.tables.RbsTstItem.RBS_TST_ITEM
import com.idrsys.ailis.req.generated.jooq.tables.RupApiReqStg.RUP_API_REQ_STG
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.Query
import org.jooq.Record
import org.jooq.SelectLimitStep
import org.jooq.impl.DSL
import org.springframework.data.domain.Pageable
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.math.BigDecimal
import java.time.LocalDateTime

@Repository
class LabsClosingCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient,
) : LabsClosingCustomRepository {

    override suspend fun findSummaryList(
        searchParam: LabsClosingSearchParam,
        pageable: Pageable,
    ): List<LabsClosingSummaryInfo> {
        val conditions = buildBaseConditions(searchParam)

        val query = dslContext.select(
            DSL.field("TO_CHAR({0}, 'YYYYMMDD')", String::class.java, RUP_API_REQ_STG.TST_REQ_DT).`as`("tst_req_dt"),
            DSL.sum(RUP_API_REQ_STG.LABS_PRICE).`as`("labs_req_amt"),
            DSL.sum(
                DSL.`when`(
                    RUP_API_REQ_STG.REQ_CAN_YN.isNull.or(RUP_API_REQ_STG.REQ_CAN_YN.eq(false)),
                    RUP_API_REQ_STG.GENOME_PRICE
                ).otherwise(BigDecimal.ZERO)
            ).`as`("genome_amt"),
            DSL.sum(
                DSL.`when`(
                    RUP_API_REQ_STG.REQ_CAN_YN.isNull.or(RUP_API_REQ_STG.REQ_CAN_YN.eq(false)),
                    RUP_API_REQ_STG.LABS_PRICE.minus(DSL.coalesce(RUP_API_REQ_STG.GENOME_PRICE, BigDecimal.ZERO))
                ).otherwise(BigDecimal.ZERO)
            ).`as`("dif_except_cancel"),
            DSL.sum(
                RUP_API_REQ_STG.LABS_PRICE.minus(DSL.coalesce(RUP_API_REQ_STG.GENOME_PRICE, BigDecimal.ZERO))
            ).`as`("dif_include_cancel")
        )
            .from(RUP_API_REQ_STG)
            .where(conditions)
            .groupBy(RUP_API_REQ_STG.TST_REQ_DT)
            .orderBy(RUP_API_REQ_STG.TST_REQ_DT)
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toLabsClosingSummaryInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun countSummary(searchParam: LabsClosingSearchParam): Long {
        val conditions = buildBaseConditions(searchParam)

        val subquery = dslContext.select(RUP_API_REQ_STG.TST_REQ_DT)
            .from(RUP_API_REQ_STG)
            .where(conditions)
            .groupBy(RUP_API_REQ_STG.TST_REQ_DT)
            .asTable("t")

        val query = dslContext.selectCount().from(subquery)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, java.lang.Long::class.java)!!.toLong() }
            .one()
            .awaitSingle()
    }

    override suspend fun findDetailList(
        searchParam: LabsClosingSearchParam,
        pageable: Pageable,
    ): List<LabsClosingDetailInfo> {
        val conditions = buildDetailConditions(searchParam)

        val query = dslContext.select(
            RUP_API_REQ_STG.API_REQ_STG_ID,
            RUP_API_REQ_STG.CUST_TST_REQ_NO,
            RUP_API_REQ_STG.CUST_TST_CD,
            RUP_API_REQ_STG.LABS_PRICE,
            RUP_API_REQ_STG.REQ_CAN_YN,
            RUP_API_REQ_STG.TST_REQ_DT,
            RUP_API_REQ_STG.TST_REQ_NO,
            RUP_API_REQ_STG.TST_CD,
            RUP_API_REQ_STG.GENOME_PRICE,
            RBS_TST_ITEM.TST_REQ_STAT_CD,
            RUP_API_REQ_STG.LABS_PRICE.minus(DSL.coalesce(RUP_API_REQ_STG.GENOME_PRICE, BigDecimal.ZERO)).`as`("diff_amt")
        )
            .from(RUP_API_REQ_STG)
            .leftJoin(RBS_TST_ITEM).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RUP_API_REQ_STG.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RUP_API_REQ_STG.TST_REQ_NO))
                    .and(RBS_TST_ITEM.TST_CD.eq(RUP_API_REQ_STG.TST_CD))
            )
            .where(conditions)
            .orderBy(RUP_API_REQ_STG.TST_REQ_DT, RUP_API_REQ_STG.CUST_TST_REQ_NO)
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toLabsClosingDetailInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun countDetail(searchParam: LabsClosingSearchParam): Long {
        val conditions = buildDetailConditions(searchParam)

        var query = dslContext.selectCount()
            .from(RUP_API_REQ_STG)
            .let { q ->
                if (searchParam.genomeCanYn != null) {
                    q.leftJoin(RBS_TST_ITEM).on(
                        RBS_TST_ITEM.TST_REQ_DT.eq(RUP_API_REQ_STG.TST_REQ_DT)
                            .and(RBS_TST_ITEM.TST_REQ_NO.eq(RUP_API_REQ_STG.TST_REQ_NO))
                            .and(RBS_TST_ITEM.TST_CD.eq(RUP_API_REQ_STG.TST_CD))
                    )
                } else q
            }
            .where(conditions)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, java.lang.Long::class.java)!!.toLong() }
            .one()
            .awaitSingle()
    }

    override suspend fun updateLabsDataSingle(item: LabsApiItem): Int {
        val now = LocalDateTime.now()
        val query = dslContext.update(RUP_API_REQ_STG)
            .set(RUP_API_REQ_STG.LABS_PRICE, item.itmamt)
            .set(RUP_API_REQ_STG.GENOME_PRICE, item.stepri)
            .set(RUP_API_REQ_STG.REQ_CAN_YN, item.canyn == "Y")
            .set(RUP_API_REQ_STG.UPDATE_DTIME, now)
            .where(RUP_API_REQ_STG.DIRECT_ACCT_CD.eq("G010000"))
            .and(RUP_API_REQ_STG.CUST_TST_REQ_NO.eq(item.reqno))
            .and(RUP_API_REQ_STG.CUST_TST_CD.eq(item.itemcd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }
        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    private fun buildBaseConditions(searchParam: LabsClosingSearchParam): List<Condition> {
        val conds = mutableListOf<Condition>()

        conds += RUP_API_REQ_STG.TST_REQ_DT.between(searchParam.startDt, searchParam.endDt)

        searchParam.custCd?.takeIf { it.isNotBlank() }?.let {
            conds += RUP_API_REQ_STG.DIRECT_ACCT_CD.eq(it)
        }

        return conds
    }

    private fun buildDetailConditions(searchParam: LabsClosingSearchParam): List<Condition> {
        val conds = buildBaseConditions(searchParam).toMutableList()

        searchParam.tstReqDt?.let {
            conds += RUP_API_REQ_STG.TST_REQ_DT.eq(it)
        }

        searchParam.startTstReqNo?.let {
            conds += RUP_API_REQ_STG.TST_REQ_NO.ge(it)
        }

        searchParam.endTstReqNo?.let {
            conds += RUP_API_REQ_STG.TST_REQ_NO.le(it)
        }

        searchParam.labsCanYn?.let {
            conds += RUP_API_REQ_STG.REQ_CAN_YN.eq(it)
        }

        searchParam.genomeCanYn?.let { isCancel ->
            if (isCancel) {
                conds += RBS_TST_ITEM.TST_REQ_STAT_CD.eq("RQST_C")
            } else {
                conds += RBS_TST_ITEM.TST_REQ_STAT_CD.ne("RQST_C")
                    .or(RBS_TST_ITEM.TST_REQ_STAT_CD.isNull)
            }
        }

        return conds
    }

    private fun applyPaging(q: SelectLimitStep<out Record>, pageable: Pageable): Query {
        return if (pageable.isUnpaged) {
            q
        } else {
            q.limit(pageable.pageSize).offset(pageable.offset)
        }
    }
}
