package com.idrsys.ailis.req.adapter.repository.tstAmend

import com.idrsys.ailis.req.adapter.persistence.mapper.toTstAmendInfo
import com.idrsys.ailis.req.application.dto.query.TstAmendInfo
import com.idrsys.ailis.req.application.dto.request.tstAmend.TstAmendSearchParam
import com.idrsys.ailis.req.application.required.repository.tstAmend.TstAmendCustomRepository
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitFirstOrNull
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.data.domain.Pageable
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.time.LocalDateTime

@Repository
class TstAmendCustomRepositoryImpl(
    private val databaseClient: DatabaseClient,
) : TstAmendCustomRepository {

    override suspend fun findByReqAndStatus(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        amendStatCd: String,
    ): TstAmendInfo? {
        val sql = """
            SELECT * FROM tst_scm.rbs_tst_amend
            WHERE tst_req_dt = :tstReqDt
              AND tst_req_no = :tstReqNo
              AND amend_stat_cd = :amendStatCd
            LIMIT 1
        """.trimIndent()

        return databaseClient.sql(sql)
            .bind("tstReqDt", tstReqDt)
            .bind("tstReqNo", tstReqNo)
            .bind("amendStatCd", amendStatCd)
            .map { row, _ -> row.toTstAmendInfo() }
            .one()
            .awaitSingleOrNull()
    }

    override suspend fun upsertPending(
        amendId: String,
        tstReqDt: LocalDate,
        tstReqNo: Long,
        custCd: String,
        custTstReqNo: String,
        custTstCd: String,
        contentSignature: String,
        patchPayload: String,
        creator: String,
    ): Boolean {
        val sql = """
            INSERT INTO tst_scm.rbs_tst_amend (
                amend_id, tst_req_dt, tst_req_no, cust_cd, cust_tst_req_no, cust_tst_cd,
                amend_stat_cd, content_signature, patch_payload, noti_requested_yn,
                creator, create_dtime, updater, update_dtime
            ) VALUES (
                :amendId, :tstReqDt, :tstReqNo, :custCd, :custTstReqNo, :custTstCd,
                'AMST_PENDING', :contentSignature, :patchPayload::jsonb, TRUE,
                :creator, NOW(), :creator, NOW()
            )
            ON CONFLICT (tst_req_dt, tst_req_no) WHERE amend_stat_cd = 'AMST_PENDING'
            DO UPDATE SET
                patch_payload = EXCLUDED.patch_payload,
                content_signature = EXCLUDED.content_signature,
                cust_tst_cd = EXCLUDED.cust_tst_cd,
                updater = EXCLUDED.updater,
                update_dtime = NOW()
            RETURNING (xmax = 0) AS is_insert
        """.trimIndent()

        return databaseClient.sql(sql)
            .bind("amendId", amendId)
            .bind("tstReqDt", tstReqDt)
            .bind("tstReqNo", tstReqNo)
            .bind("custCd", custCd)
            .bind("custTstReqNo", custTstReqNo)
            .bind("custTstCd", custTstCd)
            .bind("contentSignature", contentSignature)
            .bind("patchPayload", patchPayload)
            .bind("creator", creator)
            .map { row, _ -> row.get("is_insert", java.lang.Boolean::class.java)?.booleanValue() ?: true }
            .one()
            .awaitSingle()
    }

    override suspend fun findList(searchParam: TstAmendSearchParam, pageable: Pageable): List<TstAmendInfo> {
        val (whereClause, binder) = buildSearchCondition(searchParam)

        val sql = """
            SELECT * FROM tst_scm.rbs_tst_amend
            $whereClause
            ORDER BY create_dtime DESC
            LIMIT :limit OFFSET :offset
        """.trimIndent()

        var spec = databaseClient.sql(sql)
        spec = binder(spec)
        spec = spec.bind("limit", pageable.pageSize)
            .bind("offset", pageable.offset)

        return spec.map { row, _ -> row.toTstAmendInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun countList(searchParam: TstAmendSearchParam): Long {
        val (whereClause, binder) = buildSearchCondition(searchParam)

        val sql = """
            SELECT COUNT(*) AS cnt FROM tst_scm.rbs_tst_amend
            $whereClause
        """.trimIndent()

        var spec = databaseClient.sql(sql)
        spec = binder(spec)

        return spec.map { row, _ -> row.get("cnt", java.lang.Long::class.java)?.toLong() ?: 0L }
            .one()
            .awaitSingle()
    }

    override suspend fun findDetail(amendId: String): TstAmendInfo? {
        val sql = """
            SELECT * FROM tst_scm.rbs_tst_amend
            WHERE amend_id = :amendId
        """.trimIndent()

        return databaseClient.sql(sql)
            .bind("amendId", amendId)
            .map { row, _ -> row.toTstAmendInfo() }
            .one()
            .awaitSingleOrNull()
    }

    private fun buildSearchCondition(
        searchParam: TstAmendSearchParam
    ): Pair<String, (DatabaseClient.GenericExecuteSpec) -> DatabaseClient.GenericExecuteSpec> {
        val conditions = mutableListOf<String>()
        val binders = mutableListOf<(DatabaseClient.GenericExecuteSpec) -> DatabaseClient.GenericExecuteSpec>()

        searchParam.startDt?.let { dt ->
            conditions.add("create_dtime >= :startDt")
            binders.add { spec -> spec.bind("startDt", dt.atStartOfDay()) }
        }
        searchParam.endDt?.let { dt ->
            conditions.add("create_dtime < :endDt")
            binders.add { spec -> spec.bind("endDt", dt.plusDays(1).atStartOfDay()) }
        }
        searchParam.amendStatCd?.let { cd ->
            conditions.add("amend_stat_cd = :amendStatCd")
            binders.add { spec -> spec.bind("amendStatCd", cd) }
        }
        searchParam.custCd?.let { cd ->
            conditions.add("cust_cd = :custCd")
            binders.add { spec -> spec.bind("custCd", cd) }
        }
        searchParam.tstReqDtNo?.let { dtNo ->
            if (dtNo.length >= 8) {
                val dt = LocalDate.parse(dtNo.substring(0, 8), java.time.format.DateTimeFormatter.BASIC_ISO_DATE)
                conditions.add("tst_req_dt = :searchTstReqDt")
                binders.add { spec -> spec.bind("searchTstReqDt", dt) }
                if (dtNo.length > 8) {
                    val no = dtNo.substring(8).toLongOrNull()
                    if (no != null) {
                        conditions.add("tst_req_no = :searchTstReqNo")
                        binders.add { spec -> spec.bind("searchTstReqNo", no) }
                    }
                }
            }
        }

        val whereClause = if (conditions.isEmpty()) "" else "WHERE ${conditions.joinToString(" AND ")}"
        val combinedBinder: (DatabaseClient.GenericExecuteSpec) -> DatabaseClient.GenericExecuteSpec = { spec ->
            binders.fold(spec) { s, b -> b(s) }
        }

        return whereClause to combinedBinder
    }
}
