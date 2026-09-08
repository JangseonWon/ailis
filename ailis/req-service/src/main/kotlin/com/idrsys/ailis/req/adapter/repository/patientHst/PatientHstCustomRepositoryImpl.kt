package com.idrsys.ailis.req.adapter.repository.patientHst

import com.idrsys.ailis.req.adapter.persistence.mapper.toPatientHstListInfo
import com.idrsys.ailis.req.application.dto.query.PatientHstListInfo
import com.idrsys.ailis.req.application.dto.request.patient.PatientHstSearchParam
import com.idrsys.ailis.req.application.required.repository.patient.PatientHstCustomRepository
import com.idrsys.ailis.req.generated.jooq.tables.RbsPatientHst.RBS_PATIENT_HST
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.Query
import org.jooq.SelectLimitStep
import org.springframework.data.domain.Pageable
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class PatientHstCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : PatientHstCustomRepository {

    override suspend fun deleteByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Int {
        val query = dslContext.deleteFrom(RBS_PATIENT_HST)
            .where(RBS_PATIENT_HST.TST_REQ_DT.eq(tstReqDt))
            .and(RBS_PATIENT_HST.TST_REQ_NO.eq(tstReqNo))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun countPatientHsts(searchParam: PatientHstSearchParam): Long {
        val conditions = buildConditions(searchParam)

        val query = dslContext.selectCount()
            .from(RBS_PATIENT_HST)
            .where(conditions)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, java.lang.Long::class.java)!!.toLong() }
            .one()
            .awaitSingle()
    }

    override suspend fun findPatientHsts(
        searchParam: PatientHstSearchParam,
        pageable: Pageable
    ): List<PatientHstListInfo> {
        val conditions = buildConditions(searchParam)

        val query = dslContext.selectFrom(RBS_PATIENT_HST)
            .where(conditions)
            .orderBy(RBS_PATIENT_HST.TST_REQ_DT.desc(), RBS_PATIENT_HST.TST_REQ_NO.desc())
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toPatientHstListInfo() }
            .all()
            .asFlow()
            .toList()
    }

    private fun buildConditions(searchParam: PatientHstSearchParam): List<Condition> {
        val conds = mutableListOf<Condition>()
        conds += RBS_PATIENT_HST.USE_YN.eq(searchParam.useYn ?: false)
        searchParam.startTstReqDt?.takeIf { it.isNotBlank() }?.let {
            val startDate = LocalDate.parse(it)
            conds += RBS_PATIENT_HST.TST_REQ_DT.ge(startDate)
        }
        searchParam.endTstReqDt?.takeIf { it.isNotBlank() }?.let {
            val endDate = LocalDate.parse(it)
            conds += RBS_PATIENT_HST.TST_REQ_DT.le(endDate)
        }
        searchParam.startTstReqNo?.let {
            conds += RBS_PATIENT_HST.TST_REQ_NO.ge(it)
        }
        searchParam.endTstReqNo?.let {
            conds += RBS_PATIENT_HST.TST_REQ_NO.le(it)
        }
        searchParam.startWorkDt?.takeIf { it.isNotBlank() }?.let {
            val startWDateTime = LocalDate.parse(it).atStartOfDay()
            conds += RBS_PATIENT_HST.WORK_DTIME.ge(startWDateTime)
        }
        searchParam.endWorkDt?.takeIf { it.isNotBlank() }?.let {
            val endWDateTime = LocalDate.parse(it).atTime(23, 59, 59, 999999999)
            conds += RBS_PATIENT_HST.WORK_DTIME.lessOrEqual(endWDateTime)
        }

        return conds
    }

    private fun applyPaging(
        q: SelectLimitStep<out org.jooq.Record>,
        pageable: Pageable
    ): Query {
        return if (pageable.isUnpaged) {
            q
        } else {
            q.limit(pageable.pageSize).offset(pageable.offset)
        }
    }

}
