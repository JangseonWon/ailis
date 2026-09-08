package com.idrsys.ailis.req.adapter.repository.limsFail

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.req.adapter.persistence.mapper.toLimsFailLogInfo
import com.idrsys.ailis.req.adapter.persistence.mapper.toLimsFailLogResponse
import com.idrsys.ailis.req.application.dto.query.LimsFailLogInfo
import com.idrsys.ailis.req.application.dto.request.limsFail.LimsFailLogSearchParam
import com.idrsys.ailis.req.application.dto.response.LimsFailLogResponse
import com.idrsys.ailis.req.application.required.repository.limsFail.TbsLimsSendFailCustomRepository
import com.idrsys.ailis.req.generated.jooq.tables.TbsLimsSendFail.TBS_LIMS_SEND_FAIL
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.Query
import org.jooq.SelectLimitStep
import org.jooq.impl.DSL
import org.springframework.data.domain.Pageable
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.time.LocalDateTime

@Repository
class TbsLimsSendFailCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient,
    private val objectMapper: ObjectMapper
) : TbsLimsSendFailCustomRepository {

    override suspend fun countLimsFailLogs(param: LimsFailLogSearchParam): Long {
        val condition = buildCondition(param)
        val query = dslContext.selectCount()
            .from(TBS_LIMS_SEND_FAIL)
            .where(condition)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, java.lang.Long::class.java)!!.toLong() }
            .one()
            .awaitSingle()
    }

    override suspend fun findLimsFailLogs(
        param: LimsFailLogSearchParam,
        pageable: Pageable
    ): List<LimsFailLogResponse> {
        val condition = buildCondition(param)

        val query = dslContext.select(
            TBS_LIMS_SEND_FAIL.LIMS_FAIL_ID,
            TBS_LIMS_SEND_FAIL.TST_ITEM_ID,
            TBS_LIMS_SEND_FAIL.TST_REQ_DT,
            TBS_LIMS_SEND_FAIL.TST_REQ_NO,
            TBS_LIMS_SEND_FAIL.TST_CD,
            TBS_LIMS_SEND_FAIL.SEND_JSON,
            TBS_LIMS_SEND_FAIL.ERROR_RESPONSE,
            TBS_LIMS_SEND_FAIL.HTTP_STATUS,
            DSL.field("null_fields::text", String::class.java).`as`("null_fields_text"),
            TBS_LIMS_SEND_FAIL.RESOLVED_YN,
            TBS_LIMS_SEND_FAIL.CREATE_DTIME
        ).from(TBS_LIMS_SEND_FAIL)
            .where(condition)
            .orderBy(TBS_LIMS_SEND_FAIL.CREATE_DTIME.desc())
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toLimsFailLogResponse(objectMapper) }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findLimsFailLogInfosByIds(limsFailIds: List<String>): List<LimsFailLogInfo> {
        if (limsFailIds.isEmpty()) return emptyList()

        val query = dslContext.select(
            TBS_LIMS_SEND_FAIL.LIMS_FAIL_ID,
            TBS_LIMS_SEND_FAIL.TST_ITEM_ID,
            TBS_LIMS_SEND_FAIL.SEND_JSON
        ).from(TBS_LIMS_SEND_FAIL)
            .where(TBS_LIMS_SEND_FAIL.LIMS_FAIL_ID.`in`(limsFailIds))
            .and(TBS_LIMS_SEND_FAIL.RESOLVED_YN.eq(false))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toLimsFailLogInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findLimsFailLogInfosByReqDt(startReqDt: String, endReqDt: String): List<LimsFailLogInfo> {
        val start = LocalDate.parse(startReqDt)
        val end = LocalDate.parse(endReqDt)

        val query = dslContext.select(
            TBS_LIMS_SEND_FAIL.LIMS_FAIL_ID,
            TBS_LIMS_SEND_FAIL.TST_ITEM_ID,
            TBS_LIMS_SEND_FAIL.SEND_JSON
        ).from(TBS_LIMS_SEND_FAIL)
            .where(TBS_LIMS_SEND_FAIL.TST_REQ_DT.between(start, end))
            .and(TBS_LIMS_SEND_FAIL.RESOLVED_YN.eq(false))
            .orderBy(TBS_LIMS_SEND_FAIL.TST_REQ_DT.asc(), TBS_LIMS_SEND_FAIL.TST_REQ_NO.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toLimsFailLogInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun countUnresolvedByReqDt(startReqDt: String, endReqDt: String): Long {
        val start = LocalDate.parse(startReqDt)
        val end = LocalDate.parse(endReqDt)

        val query = dslContext.selectCount()
            .from(TBS_LIMS_SEND_FAIL)
            .where(TBS_LIMS_SEND_FAIL.TST_REQ_DT.between(start, end))
            .and(TBS_LIMS_SEND_FAIL.RESOLVED_YN.eq(false))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, java.lang.Long::class.java)!!.toLong() }
            .one()
            .awaitSingle()
    }

    override suspend fun updateResolvedYn(limsFailIds: List<String>, resolvedYn: Boolean): Int {
        if (limsFailIds.isEmpty()) return 0
        val now = LocalDateTime.now()

        val query = dslContext.update(TBS_LIMS_SEND_FAIL)
            .set(TBS_LIMS_SEND_FAIL.RESOLVED_YN, resolvedYn)
            .set(TBS_LIMS_SEND_FAIL.UPDATER, "UI")
            .set(TBS_LIMS_SEND_FAIL.UPDATE_DTIME, now)
            .where(TBS_LIMS_SEND_FAIL.LIMS_FAIL_ID.`in`(limsFailIds))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    private fun buildCondition(param: LimsFailLogSearchParam): Condition {
        var condition: Condition = DSL.trueCondition()

        param.startReqDt?.takeIf { it.isNotBlank() }?.let {
            condition = condition.and(TBS_LIMS_SEND_FAIL.TST_REQ_DT.ge(LocalDate.parse(it)))
        }
        param.endReqDt?.takeIf { it.isNotBlank() }?.let {
            condition = condition.and(TBS_LIMS_SEND_FAIL.TST_REQ_DT.le(LocalDate.parse(it)))
        }
        param.startSendDt?.takeIf { it.isNotBlank() }?.let {
            condition = condition.and(TBS_LIMS_SEND_FAIL.CREATE_DTIME.ge(LocalDate.parse(it).atStartOfDay()))
        }
        param.endSendDt?.takeIf { it.isNotBlank() }?.let {
            condition = condition.and(TBS_LIMS_SEND_FAIL.CREATE_DTIME.le(LocalDate.parse(it).atTime(23, 59, 59, 999999999)))
        }
        param.tstReqNo?.let {
            condition = condition.and(TBS_LIMS_SEND_FAIL.TST_REQ_NO.eq(it))
        }
        param.tstCd?.takeIf { it.isNotBlank() }?.let {
            condition = condition.and(TBS_LIMS_SEND_FAIL.TST_CD.eq(it))
        }
        when (param.hasNullField) {
            "HAS_NULL" -> condition = condition.and(TBS_LIMS_SEND_FAIL.NULL_FIELDS.isNotNull)
            "NO_NULL"  -> condition = condition.and(TBS_LIMS_SEND_FAIL.NULL_FIELDS.isNull)
        }

        return condition
    }

    private fun applyPaging(q: SelectLimitStep<out org.jooq.Record>, pageable: Pageable): Query {
        return if (pageable.isUnpaged) q
        else q.limit(pageable.pageSize).offset(pageable.offset)
    }
}
