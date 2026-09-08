package com.idrsys.ailis.req.adapter.repository.tstReport

import com.idrsys.ailis.req.adapter.persistence.mapper.toTstReportInfo
import com.idrsys.ailis.req.application.dto.query.TstReportInfo
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportAttachmentPatchCommand
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportReplaceCommand
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportResultTextPatchCommand
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportUpsertCommand
import com.idrsys.ailis.req.application.required.repository.tstReport.TstReportHstRepository
import com.idrsys.ailis.req.application.required.repository.tstReport.TstReportInnerRepository
import com.idrsys.ailis.req.domain.enums.HstCd
import com.idrsys.ailis.req.domain.model.TstReportHst
import com.idrsys.ailis.req.generated.jooq.tables.TbsTstReport.TBS_TST_REPORT
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.jooq.DSLContext
import org.jooq.Field
import org.jooq.impl.DSL
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID

@Repository
class TstReportInnerRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient,
    private val tstReportHstRepository: TstReportHstRepository
) : TstReportInnerRepository {

    override suspend fun findByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): TstReportInfo? {
        val query = dslContext.selectFrom(TBS_TST_REPORT)
            .where(TBS_TST_REPORT.TST_REQ_DT.eq(tstReqDt))
            .and(TBS_TST_REPORT.TST_REQ_NO.eq(tstReqNo))
            .and(TBS_TST_REPORT.TST_CD.eq(tstCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTstReportInfo() }
            .one()
            .awaitSingleOrNull()
    }

    override suspend fun findByKeys(keys: List<Triple<LocalDate, Long, String>>): List<TstReportInfo> {
        if (keys.isEmpty()) return emptyList()

        val conditions = keys.map { (tstReqDt, tstReqNo, tstCd) ->
            TBS_TST_REPORT.TST_REQ_DT.eq(tstReqDt)
                .and(TBS_TST_REPORT.TST_REQ_NO.eq(tstReqNo))
                .and(TBS_TST_REPORT.TST_CD.eq(tstCd))
        }

        val query = dslContext.selectFrom(TBS_TST_REPORT)
            .where(DSL.or(conditions))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTstReportInfo() }
            .all()
            .collectList()
            .awaitSingle()
    }

    override suspend fun upsert(command: TstReportUpsertCommand): TstReportInfo {
        val now = LocalDateTime.now()
        val newId = UUID.randomUUID().toString()

        val query = dslContext.insertInto(TBS_TST_REPORT)
            .set(TBS_TST_REPORT.TST_REPORT_ID, newId)
            .set(TBS_TST_REPORT.TST_REQ_DT, command.tstReqDt)
            .set(TBS_TST_REPORT.TST_REQ_NO, command.tstReqNo)
            .set(TBS_TST_REPORT.TST_CD, command.tstCd)
            .set(TBS_TST_REPORT.TRANSMISSION_ID, command.transmissionId)
            .set(TBS_TST_REPORT.MEMO, command.memo)
            .set(TBS_TST_REPORT.LIMS_RCV_DTIME, command.limsRcvDtime)
            .set(TBS_TST_REPORT.RST_SHORT, command.rstShort)
            .set(TBS_TST_REPORT.RST_TXT, command.rstTxt)
            .set(TBS_TST_REPORT.ATCH_GRUP_ID, command.atchGrupId)
            .set(TBS_TST_REPORT.DELIVERY_YN, false)
            .set(TBS_TST_REPORT.CREATOR, command.updater)
            .set(TBS_TST_REPORT.CREATE_DTIME, now)
            .set(TBS_TST_REPORT.UPDATER, command.updater)
            .set(TBS_TST_REPORT.UPDATE_DTIME, now)
            .onConflict(TBS_TST_REPORT.TST_REQ_DT, TBS_TST_REPORT.TST_REQ_NO, TBS_TST_REPORT.TST_CD)
            .doUpdate()
            .set(TBS_TST_REPORT.TRANSMISSION_ID, DSL.coalesce(excluded(TBS_TST_REPORT.TRANSMISSION_ID), TBS_TST_REPORT.TRANSMISSION_ID))
            .set(TBS_TST_REPORT.MEMO, DSL.coalesce(excluded(TBS_TST_REPORT.MEMO), TBS_TST_REPORT.MEMO))
            .set(TBS_TST_REPORT.LIMS_RCV_DTIME, DSL.coalesce(excluded(TBS_TST_REPORT.LIMS_RCV_DTIME), TBS_TST_REPORT.LIMS_RCV_DTIME))
            .set(TBS_TST_REPORT.RST_SHORT, DSL.coalesce(excluded(TBS_TST_REPORT.RST_SHORT), TBS_TST_REPORT.RST_SHORT))
            .set(TBS_TST_REPORT.RST_TXT, DSL.coalesce(excluded(TBS_TST_REPORT.RST_TXT), TBS_TST_REPORT.RST_TXT))
            .set(TBS_TST_REPORT.ATCH_GRUP_ID, DSL.coalesce(excluded(TBS_TST_REPORT.ATCH_GRUP_ID), TBS_TST_REPORT.ATCH_GRUP_ID))
            .set(TBS_TST_REPORT.UPDATER, command.updater)
            .set(TBS_TST_REPORT.UPDATE_DTIME, now)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v ->
            sql = if (v != null) sql.bind(i, v) else sql.bindNull(i, String::class.java)
        }
        sql.fetch().rowsUpdated().awaitSingle()

        return findByKey(command.tstReqDt, command.tstReqNo, command.tstCd)!!
    }

    private fun <T> excluded(field: Field<T>): Field<T> =
        DSL.field(DSL.name("excluded", field.name), field.dataType)

    override suspend fun replace(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: TstReportReplaceCommand
    ): TstReportInfo {
        val now = LocalDateTime.now()
        val existing = findByKey(tstReqDt, tstReqNo, tstCd)

        if (existing != null) {
            // 기존 row 스냅샷 → hst insert
            tstReportHstRepository.insert(
                TstReportHst(
                    hstCd = HstCd.CREATE.code,
                    hstMemo = "LIMS 파일 재전송",
                    worker = "LIMS",
                    workDtime = now,
                    tstReqDt = existing.tstReqDt,
                    tstReqNo = existing.tstReqNo,
                    tstCd = existing.tstCd,
                    memo = existing.memo,
                    limsRcvDtime = existing.limsRcvDtime,
                    transmissionId = existing.transmissionId,
                    rstShort = existing.rstShort,
                    rstTxt = existing.rstTxt,
                    atchGrupId = existing.atchGrupId,
                    rstUrl = existing.rstUrl,
                    deliveryYn = existing.deliveryYn,
                    deliveryCd = existing.deliveryCd,
                    deliveryDtime = existing.deliveryDtime,
                    deliverer = existing.deliverer,
                    creator = existing.creator,
                    createDtime = existing.createDtime,
                    updater = existing.updater,
                    updateDtime = existing.updateDtime
                )
            )

            // 기존 report delete
            deleteByKey(tstReqDt, tstReqNo, tstCd)
        }

        // 새 report insert (ON CONFLICT → UPDATE: 동시 요청 시 DuplicateKeyException 방지)
        val newId = UUID.randomUUID().toString()
        val insertQuery = dslContext.insertInto(TBS_TST_REPORT)
            .set(TBS_TST_REPORT.TST_REPORT_ID, newId)
            .set(TBS_TST_REPORT.TST_REQ_DT, tstReqDt)
            .set(TBS_TST_REPORT.TST_REQ_NO, tstReqNo)
            .set(TBS_TST_REPORT.TST_CD, tstCd)
            .set(TBS_TST_REPORT.TRANSMISSION_ID, command.transmissionId)
            .set(TBS_TST_REPORT.ATCH_GRUP_ID, command.atchGrupId)
            .set(TBS_TST_REPORT.DELIVERY_YN, false)
            .set(TBS_TST_REPORT.CREATOR, command.updater)
            .set(TBS_TST_REPORT.CREATE_DTIME, now)
            .set(TBS_TST_REPORT.UPDATER, command.updater)
            .set(TBS_TST_REPORT.UPDATE_DTIME, now)
            .onConflict(TBS_TST_REPORT.TST_REQ_DT, TBS_TST_REPORT.TST_REQ_NO, TBS_TST_REPORT.TST_CD)
            .doUpdate()
            .set(TBS_TST_REPORT.TRANSMISSION_ID, command.transmissionId)
            .set(TBS_TST_REPORT.ATCH_GRUP_ID, command.atchGrupId)
            .set(TBS_TST_REPORT.DELIVERY_YN, false)
            .set(TBS_TST_REPORT.UPDATER, command.updater)
            .set(TBS_TST_REPORT.UPDATE_DTIME, now)

        var insertSql = databaseClient.sql(insertQuery.sql)
        insertQuery.bindValues.forEachIndexed { i, v ->
            insertSql = if (v != null) insertSql.bind(i, v) else insertSql.bindNull(i, String::class.java)
        }
        insertSql.fetch().rowsUpdated().awaitSingle()

        return findByKey(tstReqDt, tstReqNo, tstCd)!!
    }

    override suspend fun patchAttachment(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: TstReportAttachmentPatchCommand
    ): Int {
        val now = LocalDateTime.now()

        val query = dslContext.update(TBS_TST_REPORT)
            .set(TBS_TST_REPORT.ATCH_GRUP_ID, command.atchGrupId)
            .set(TBS_TST_REPORT.UPDATER, command.updater)
            .set(TBS_TST_REPORT.UPDATE_DTIME, now)
            .where(TBS_TST_REPORT.TST_REQ_DT.eq(tstReqDt))
            .and(TBS_TST_REPORT.TST_REQ_NO.eq(tstReqNo))
            .and(TBS_TST_REPORT.TST_CD.eq(tstCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun patchResultText(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: TstReportResultTextPatchCommand
    ): Int {
        val now = LocalDateTime.now()

        val query = dslContext.update(TBS_TST_REPORT)
            .set(TBS_TST_REPORT.RST_SHORT, command.rstShort)
            .set(TBS_TST_REPORT.RST_TXT, command.rstTxt)
            .set(TBS_TST_REPORT.UPDATER, command.updater)
            .set(TBS_TST_REPORT.UPDATE_DTIME, now)
            .where(TBS_TST_REPORT.TST_REQ_DT.eq(tstReqDt))
            .and(TBS_TST_REPORT.TST_REQ_NO.eq(tstReqNo))
            .and(TBS_TST_REPORT.TST_CD.eq(tstCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun deleteWithHistory(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): Int {
        val now = LocalDateTime.now()
        val existing = findByKey(tstReqDt, tstReqNo, tstCd)

        if (existing != null) {
            tstReportHstRepository.insert(
                TstReportHst(
                    hstCd = HstCd.DELETE.code,
                    hstMemo = "LIMS 파일 삭제",
                    worker = "LIMS",
                    workDtime = now,
                    tstReqDt = existing.tstReqDt,
                    tstReqNo = existing.tstReqNo,
                    tstCd = existing.tstCd,
                    memo = existing.memo,
                    limsRcvDtime = existing.limsRcvDtime,
                    transmissionId = existing.transmissionId,
                    rstShort = existing.rstShort,
                    rstTxt = existing.rstTxt,
                    atchGrupId = existing.atchGrupId,
                    rstUrl = existing.rstUrl,
                    deliveryYn = existing.deliveryYn,
                    deliveryCd = existing.deliveryCd,
                    deliveryDtime = existing.deliveryDtime,
                    deliverer = existing.deliverer,
                    creator = existing.creator,
                    createDtime = existing.createDtime,
                    updater = existing.updater,
                    updateDtime = existing.updateDtime
                )
            )
        }

        return deleteByKey(tstReqDt, tstReqNo, tstCd)
    }

    override suspend fun deleteByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): Int {
        val query = dslContext.deleteFrom(TBS_TST_REPORT)
            .where(TBS_TST_REPORT.TST_REQ_DT.eq(tstReqDt))
            .and(TBS_TST_REPORT.TST_REQ_NO.eq(tstReqNo))
            .and(TBS_TST_REPORT.TST_CD.eq(tstCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }
}
