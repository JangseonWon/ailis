package com.idrsys.ailis.req.adapter.repository.spcm

import com.idrsys.ailis.req.adapter.persistence.mapper.toSpcmInfo
import com.idrsys.ailis.req.application.dto.query.BarcodeItemInfo
import com.idrsys.ailis.req.application.dto.query.SpcmInfo
import com.idrsys.ailis.req.application.required.repository.spcm.SpcmCustomRepository
import com.idrsys.ailis.req.generated.jooq.tables.BbsSpcm.BBS_SPCM
import com.idrsys.ailis.req.generated.jooq.tables.BtsSpcm.BTS_SPCM
import com.idrsys.ailis.req.generated.jooq.tables.RbsPatient.RBS_PATIENT
import com.idrsys.ailis.req.generated.jooq.tables.RbsSpcm.RBS_SPCM
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class SpcmCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : SpcmCustomRepository {

    private fun barcodeItemSelect() = dslContext
        .select(
            RBS_SPCM.TST_REQ_DT,
            RBS_SPCM.TST_REQ_NO,
            RBS_SPCM.SPCM_NO,
            RBS_SPCM.SPCM_CD,
            BBS_SPCM.SPCM_NM,
            RBS_PATIENT.PAT_NM,
            RBS_PATIENT.HOSP_CHART_NO,
            RBS_PATIENT.CUST_CD,
            RBS_PATIENT.DIRECT_ACCT_CD,
            RBS_PATIENT.DIRECT_ACCT_BAR,
        )
        .from(RBS_SPCM)
        .join(RBS_PATIENT).on(
            RBS_SPCM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                .and(RBS_SPCM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
        )
        .leftJoin(BBS_SPCM).on(RBS_SPCM.SPCM_CD.eq(BBS_SPCM.SPCM_CD))

    private fun rowToBarcodeItemInfo(row: io.r2dbc.spi.Row) = BarcodeItemInfo(
        tstReqDt = row.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = row.get("tst_req_no", Long::class.javaObjectType)!!,
        spcmNo = row.get("spcm_no", Integer::class.javaObjectType)!!.toInt(),
        spcmCd = row.get("spcm_cd", String::class.java)!!,
        spcmNm = row.get("spcm_nm", String::class.java),
        patNm = row.get("pat_nm", String::class.java),
        hospChartNo = row.get("hosp_chart_no", String::class.java),
        custCd = row.get("cust_cd", String::class.java),
        directAcctCd = row.get("direct_acct_cd", String::class.java),
        directAcctBar = row.get("direct_acct_bar", String::class.java),
    )

    override suspend fun findBarcodeItemsByPatientRequests(requests: List<Pair<LocalDate, Long>>): List<BarcodeItemInfo> {
        if (requests.isEmpty()) return emptyList()
        val condition = requests
            .map { (dt, no) -> RBS_SPCM.TST_REQ_DT.eq(dt).and(RBS_SPCM.TST_REQ_NO.eq(no)) }
            .reduce { a, b -> a.or(b) }
        val query = barcodeItemSelect()
            .where(condition)
            .orderBy(RBS_SPCM.TST_REQ_DT.asc(), RBS_SPCM.TST_REQ_NO.asc(), RBS_SPCM.SPCM_NO.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> rowToBarcodeItemInfo(row) }
            .all().asFlow().toList()
    }

    override suspend fun countBarcodeItemsByDate(tstReqDt: LocalDate, startTstReqNo: Long?, endTstReqNo: Long?): Long {
        var condition = RBS_SPCM.TST_REQ_DT.eq(tstReqDt)
        if (startTstReqNo != null) condition = condition.and(RBS_SPCM.TST_REQ_NO.ge(startTstReqNo))
        if (endTstReqNo != null) condition = condition.and(RBS_SPCM.TST_REQ_NO.le(endTstReqNo))

        val query = dslContext.selectCount()
            .from(RBS_SPCM)
            .where(condition)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.get(0, Long::class.javaObjectType) ?: 0L }
            .one().awaitSingle()
    }

    override suspend fun findBarcodeItemsByDate(tstReqDt: LocalDate, startTstReqNo: Long?, endTstReqNo: Long?, offset: Int, limit: Int): List<BarcodeItemInfo> {
        var condition = RBS_SPCM.TST_REQ_DT.eq(tstReqDt)
        if (startTstReqNo != null) condition = condition.and(RBS_SPCM.TST_REQ_NO.ge(startTstReqNo))
        if (endTstReqNo != null) condition = condition.and(RBS_SPCM.TST_REQ_NO.le(endTstReqNo))

        val query = barcodeItemSelect()
            .where(condition)
            .orderBy(RBS_SPCM.TST_REQ_DT.asc(), RBS_SPCM.TST_REQ_NO.asc(), RBS_SPCM.SPCM_NO.asc())
            .limit(limit)
            .offset(offset)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> rowToBarcodeItemInfo(row) }
            .all().asFlow().toList()
    }

    override suspend fun findSpcmsByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): List<SpcmInfo> {
        val query = dslContext.selectFrom(RBS_SPCM)
            .where(RBS_SPCM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_SPCM.TST_REQ_NO.eq(tstReqNo))
            .orderBy(RBS_SPCM.SPCM_NO)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toSpcmInfo() }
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
        val query = dslContext.update(RBS_SPCM)
            .set(RBS_SPCM.SPCM_STAT_CD, "RQST_C")
            .set(RBS_SPCM.UPDATER, worker)
            .set(RBS_SPCM.UPDATE_DTIME, now)
            .where(RBS_SPCM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_SPCM.TST_REQ_NO.eq(tstReqNo))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun deleteByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Int {
        val query = dslContext.deleteFrom(RBS_SPCM)
            .where(RBS_SPCM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_SPCM.TST_REQ_NO.eq(tstReqNo))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun deleteByTstReqDtAndTstReqNoAndSpcmCd(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        spcmCd: String
    ): Int {
        val query = dslContext.deleteFrom(RBS_SPCM)
            .where(RBS_SPCM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_SPCM.TST_REQ_NO.eq(tstReqNo))
            .and(RBS_SPCM.SPCM_CD.eq(spcmCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun deleteByTstReqDtAndTstReqNoAndSpcmCds(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        spcmCds: List<String>
    ): Int {
        // Handle empty list edge case
        if (spcmCds.isEmpty()) {
            return 0
        }

        val query = dslContext.deleteFrom(RBS_SPCM)
            .where(RBS_SPCM.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_SPCM.TST_REQ_NO.eq(tstReqNo))
            .and(RBS_SPCM.SPCM_CD.`in`(spcmCds))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun findRepresentativeSpcmCdByTstCd(tstCd: String): String? {
        val query = dslContext.select(BTS_SPCM.SPCM_CD)
            .from(BTS_SPCM)
            .where(BTS_SPCM.TST_CD.eq(tstCd))
            .and(BTS_SPCM.SORT_ORDER.eq(0))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.get("spcm_cd", String::class.java) }
            .one()
            .awaitSingleOrNull()
    }
}
