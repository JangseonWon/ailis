package com.idrsys.ailis.req.adapter.repository.custItemSales

import com.idrsys.ailis.req.adapter.persistence.mapper.toCustItemSalesInfo
import com.idrsys.ailis.req.application.dto.query.CustItemSalesInfo
import com.idrsys.ailis.req.application.required.repository.custItemSales.CustItemSalesCustomRepository
import com.idrsys.ailis.req.generated.jooq.tables.BtsItem.BTS_ITEM
import com.idrsys.ailis.req.generated.jooq.tables.RbsPatient.RBS_PATIENT
import com.idrsys.ailis.req.generated.jooq.tables.RbsTstItem.RBS_TST_ITEM
import com.idrsys.ailis.req.generated.jooq.tables.RupApiReqStg.RUP_API_REQ_STG
import com.idrsys.ailis.req.generated.jooq.tables.TbsTstReport.TBS_TST_REPORT
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.Field
import org.jooq.Query
import org.jooq.SelectLimitStep
import org.jooq.SortField
import org.jooq.impl.DSL
import org.springframework.data.domain.Pageable
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
class CustItemSalesCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient,
) : CustItemSalesCustomRepository {

    companion object {
        val sortFieldMap: Map<String, Field<*>> = mapOf(
            "tstReqDt" to RBS_TST_ITEM.TST_REQ_DT,
            "tstReqNo" to RBS_TST_ITEM.TST_REQ_NO,
            "tstCd" to RBS_TST_ITEM.TST_CD,
            "tstNm" to BTS_ITEM.TST_NM,
            "tstLargeCateCd" to BTS_ITEM.TST_LARGE_CATE_CD,
            "tstMediumCateCd" to BTS_ITEM.TST_MEDIUM_CATE_CD,
            "insuApplyCd" to BTS_ITEM.INSU_APPLY_CD,
            "supval" to RBS_TST_ITEM.SUPVAL,
            "custCd" to RBS_PATIENT.CUST_CD,
            "patNm" to RBS_PATIENT.PAT_NM,
            "tstReqDivCd" to RBS_TST_ITEM.TST_REQ_DIV_CD,
            "limsTatDt" to RBS_TST_ITEM.LIMS_TAT_DT,
            "limsRcvDtime" to TBS_TST_REPORT.LIMS_RCV_DTIME,
            "rstShort" to TBS_TST_REPORT.RST_SHORT,
            "reqCanYn" to RUP_API_REQ_STG.REQ_CAN_YN,
        )

        val defaultSort: List<SortField<*>> = listOf(
            RBS_TST_ITEM.TST_REQ_DT.desc(),
            RBS_TST_ITEM.TST_REQ_NO.desc(),
        )
    }

    override suspend fun findCustItemSales(
        conditions: List<Condition>,
        pageable: Pageable,
        sortFields: List<SortField<*>>,
    ): List<CustItemSalesInfo> {
        val query = buildSelectQuery()
            .where(conditions)
            .orderBy(sortFields.ifEmpty { defaultSort })
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.toCustItemSalesInfo() }.all().asFlow().toList()
    }

    override suspend fun countCustItemSales(conditions: List<Condition>): Long {
        val query = dslContext.selectCount()
            .from(RBS_TST_ITEM)
            .innerJoin(RBS_PATIENT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .innerJoin(BTS_ITEM).on(RBS_TST_ITEM.TST_CD.eq(BTS_ITEM.TST_CD))
            .leftJoin(TBS_TST_REPORT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(TBS_TST_REPORT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(TBS_TST_REPORT.TST_REQ_NO))
                    .and(RBS_TST_ITEM.TST_CD.eq(TBS_TST_REPORT.TST_CD))
            )
            .leftJoin(RUP_API_REQ_STG).on(
                RBS_PATIENT.DIRECT_ACCT_BAR.eq(RUP_API_REQ_STG.CUST_TST_REQ_NO)
                    .and(RBS_TST_ITEM.TST_CD.eq(RUP_API_REQ_STG.TST_CD))
            )
            .where(conditions)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.get(0, Long::class.javaObjectType) ?: 0L }
            .one()
            .awaitSingleOrNull() ?: 0L
    }

    private fun buildSelectQuery() = dslContext.select(
        RBS_TST_ITEM.TST_ITEM_ID,
        RBS_TST_ITEM.TST_REQ_DT,
        RBS_TST_ITEM.TST_REQ_NO,
        RBS_TST_ITEM.TST_CD,
        RBS_TST_ITEM.DEMAND_CHARGE,
        RBS_TST_ITEM.SUPVAL,
        RBS_TST_ITEM.ADDTAX,
        RBS_TST_ITEM.TST_REQ_DIV_CD,
        RBS_TST_ITEM.LIMS_TAT_DT,
        BTS_ITEM.TST_NM,
        BTS_ITEM.TST_LARGE_CATE_CD,
        BTS_ITEM.TST_MEDIUM_CATE_CD,
        BTS_ITEM.INSU_APPLY_CD,
        RBS_PATIENT.CUST_CD,
        RBS_PATIENT.PAT_NM,
        RBS_PATIENT.DIRECT_ACCT_BAR,
        TBS_TST_REPORT.LIMS_RCV_DTIME,
        TBS_TST_REPORT.RST_SHORT,
        TBS_TST_REPORT.RST_TXT,
        TBS_TST_REPORT.ATCH_GRUP_ID,
        RUP_API_REQ_STG.REQ_CAN_YN,
        RUP_API_REQ_STG.LABS_PRICE,

    )
        .from(RBS_TST_ITEM)
        .innerJoin(RBS_PATIENT).on(
            RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
        )
        .innerJoin(BTS_ITEM).on(RBS_TST_ITEM.TST_CD.eq(BTS_ITEM.TST_CD))
        .leftJoin(TBS_TST_REPORT).on(
            RBS_TST_ITEM.TST_REQ_DT.eq(TBS_TST_REPORT.TST_REQ_DT)
                .and(RBS_TST_ITEM.TST_REQ_NO.eq(TBS_TST_REPORT.TST_REQ_NO))
                .and(RBS_TST_ITEM.TST_CD.eq(TBS_TST_REPORT.TST_CD))
        )
        .leftJoin(RUP_API_REQ_STG).on(
            RBS_PATIENT.DIRECT_ACCT_BAR.eq(RUP_API_REQ_STG.CUST_TST_REQ_NO)
                .and(RBS_TST_ITEM.TST_CD.eq(RUP_API_REQ_STG.TST_CD))
        )

    private fun applyPaging(q: SelectLimitStep<out org.jooq.Record>, pageable: Pageable): Query {
        return if (pageable.isUnpaged) q
        else q.limit(pageable.pageSize).offset(pageable.offset)
    }
}
