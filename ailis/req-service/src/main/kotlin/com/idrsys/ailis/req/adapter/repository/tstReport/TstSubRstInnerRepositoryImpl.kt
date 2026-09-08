package com.idrsys.ailis.req.adapter.repository.tstReport

import com.idrsys.ailis.req.adapter.persistence.mapper.toTstSubRstInfo
import com.idrsys.ailis.req.application.dto.query.TstSubRstInfo
import com.idrsys.ailis.req.application.dto.request.tstReport.TstSubRstItemCommand
import com.idrsys.ailis.req.application.required.repository.tstReport.TstSubRstInnerRepository
import com.idrsys.ailis.req.generated.jooq.tables.BtsItemSub.BTS_ITEM_SUB
import com.idrsys.ailis.req.generated.jooq.tables.TbsTstSubRst.TBS_TST_SUB_RST
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@Repository
class TstSubRstInnerRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : TstSubRstInnerRepository {

    override suspend fun findAllByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): List<TstSubRstInfo> {
        val query = dslContext.selectFrom(TBS_TST_SUB_RST)
            .where(TBS_TST_SUB_RST.TST_REQ_DT.eq(tstReqDt))
            .and(TBS_TST_SUB_RST.TST_REQ_NO.eq(tstReqNo))
            .and(TBS_TST_SUB_RST.TST_CD.eq(tstCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTstSubRstInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun upsertAll(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        items: List<TstSubRstItemCommand>,
        updater: String
    ) {
        val now = LocalDateTime.now()

        val deleteQuery = dslContext.deleteFrom(TBS_TST_SUB_RST)
            .where(TBS_TST_SUB_RST.TST_REQ_DT.eq(tstReqDt))
            .and(TBS_TST_SUB_RST.TST_REQ_NO.eq(tstReqNo))
            .and(TBS_TST_SUB_RST.TST_CD.eq(tstCd))

        var deleteSql = databaseClient.sql(deleteQuery.sql)
        deleteQuery.bindValues.forEachIndexed { i, v -> deleteSql = deleteSql.bind(i, v) }
        deleteSql.fetch().rowsUpdated().awaitSingle()

        for (item in items) {
            val insertQuery = dslContext.insertInto(TBS_TST_SUB_RST)
                .set(TBS_TST_SUB_RST.TST_SUB_RST_ID, UUID.randomUUID().toString())
                .set(TBS_TST_SUB_RST.TST_REQ_DT, tstReqDt)
                .set(TBS_TST_SUB_RST.TST_REQ_NO, tstReqNo)
                .set(TBS_TST_SUB_RST.TST_CD, tstCd)
                .set(TBS_TST_SUB_RST.TST_SUB_CD, item.tstSubCd)
                .set(TBS_TST_SUB_RST.TST_RST, item.tstRst)
                .set(TBS_TST_SUB_RST.CREATOR, updater)
                .set(TBS_TST_SUB_RST.CREATE_DTIME, now)
                .set(TBS_TST_SUB_RST.UPDATER, updater)
                .set(TBS_TST_SUB_RST.UPDATE_DTIME, now)

            var insertSql = databaseClient.sql(insertQuery.sql)
            insertQuery.bindValues.forEachIndexed { i, v ->
                insertSql = if (v != null) insertSql.bind(i, v) else insertSql.bindNull(i, String::class.java)
            }
            insertSql.fetch().rowsUpdated().awaitSingle()
        }
    }

    override suspend fun findInvalidSubCds(tstCd: String, tstSubCds: List<String>): List<String> {
        val query = dslContext.select(BTS_ITEM_SUB.TST_SUB_CD)
            .from(BTS_ITEM_SUB)
            .where(BTS_ITEM_SUB.TST_CD.eq(tstCd))
            .and(BTS_ITEM_SUB.TST_SUB_CD.`in`(tstSubCds))
            .and(BTS_ITEM_SUB.USE_YN.eq(true))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        val validSubCds = sql
            .map { row, _ -> row.get("tst_sub_cd", String::class.java)!! }
            .all()
            .collectList()
            .awaitSingle()

        return tstSubCds.filter { it !in validSubCds }
    }
}
