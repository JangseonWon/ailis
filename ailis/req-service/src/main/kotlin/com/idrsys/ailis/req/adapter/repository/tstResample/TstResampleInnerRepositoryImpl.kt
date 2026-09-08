package com.idrsys.ailis.req.adapter.repository.tstResample

import com.idrsys.ailis.req.adapter.persistence.mapper.toTstResampleInfo
import com.idrsys.ailis.req.application.dto.query.TstResampleInfo
import com.idrsys.ailis.req.application.dto.request.tstResample.TstResampleUpsertCommand
import com.idrsys.ailis.req.application.required.repository.tstResample.TstResampleInnerRepository
import com.idrsys.ailis.req.generated.jooq.tables.RbsTstResample.RBS_TST_RESAMPLE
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

/**
 * rbs_tst_resample 저장소 구현. tbs_tst_report의 upsert(TstReportInnerRepositoryImpl)와 같은 방식이다:
 * jOOQ로 SQL을 만들고 R2DBC DatabaseClient로 실행한다.
 */
@Repository
class TstResampleInnerRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : TstResampleInnerRepository {

    override suspend fun findByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): TstResampleInfo? {
        val query = dslContext.selectFrom(RBS_TST_RESAMPLE)
            .where(RBS_TST_RESAMPLE.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_TST_RESAMPLE.TST_REQ_NO.eq(tstReqNo))
            .and(RBS_TST_RESAMPLE.TST_CD.eq(tstCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTstResampleInfo() }
            .one()
            .awaitSingleOrNull()
    }

    /**
     * ON CONFLICT (tst_req_dt, tst_req_no, tst_cd) 는 rbs_tst_resample_unique 제약을 탄다.
     * - 신규: 모든 컬럼 insert. resample_req_dtime 이 없으면 수신 시각.
     * - 충돌: 사유코드·요청일시는 새 값으로 덮어쓴다 (LIMS의 최신 판단이 우선).
     *         memo 는 새 값이 null 이면 기존 값을 유지한다 (사유코드만 다시 보내는 재전송이 이전 메모를 지우지 않게).
     *         서비스가 공백 memo 를 null 로 정규화해 넘기므로 "" 로 덮어써지는 경우는 없다.
     *         tst_resample_id, creator, create_dtime 은 유지한다.
     */
    override suspend fun upsert(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        command: TstResampleUpsertCommand
    ): TstResampleInfo {
        val now = LocalDateTime.now()
        val resampleReqDtime = command.resampleReqDtime ?: now

        val query = dslContext.insertInto(RBS_TST_RESAMPLE)
            .set(RBS_TST_RESAMPLE.TST_RESAMPLE_ID, UUID.randomUUID().toString())
            .set(RBS_TST_RESAMPLE.TST_REQ_DT, tstReqDt)
            .set(RBS_TST_RESAMPLE.TST_REQ_NO, tstReqNo)
            .set(RBS_TST_RESAMPLE.TST_CD, tstCd)
            .set(RBS_TST_RESAMPLE.RESAMPLE_CD, command.resampleCd)
            .set(RBS_TST_RESAMPLE.MEMO, command.memo)
            .set(RBS_TST_RESAMPLE.RESAMPLE_REQ_DTIME, resampleReqDtime)
            .set(RBS_TST_RESAMPLE.CREATOR, command.updater)
            .set(RBS_TST_RESAMPLE.CREATE_DTIME, now)
            .set(RBS_TST_RESAMPLE.UPDATER, command.updater)
            .set(RBS_TST_RESAMPLE.UPDATE_DTIME, now)
            .onConflict(RBS_TST_RESAMPLE.TST_REQ_DT, RBS_TST_RESAMPLE.TST_REQ_NO, RBS_TST_RESAMPLE.TST_CD)
            .doUpdate()
            .set(RBS_TST_RESAMPLE.RESAMPLE_CD, excluded(RBS_TST_RESAMPLE.RESAMPLE_CD))
            .set(RBS_TST_RESAMPLE.RESAMPLE_REQ_DTIME, excluded(RBS_TST_RESAMPLE.RESAMPLE_REQ_DTIME))
            .set(RBS_TST_RESAMPLE.MEMO, DSL.coalesce(excluded(RBS_TST_RESAMPLE.MEMO), RBS_TST_RESAMPLE.MEMO))
            .set(RBS_TST_RESAMPLE.UPDATER, command.updater)
            .set(RBS_TST_RESAMPLE.UPDATE_DTIME, now)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v ->
            // null 이 될 수 있는 바인드는 memo(varchar) 하나뿐이다
            sql = if (v != null) sql.bind(i, v) else sql.bindNull(i, String::class.java)
        }
        sql.fetch().rowsUpdated().awaitSingle()

        return findByKey(tstReqDt, tstReqNo, tstCd)
            ?: throw IllegalStateException("rbs_tst_resample upsert 직후 조회 실패: $tstReqDt/$tstReqNo/$tstCd")
    }

    private fun <T> excluded(field: Field<T>): Field<T> =
        DSL.field(DSL.name("excluded", field.name), field.dataType)
}
