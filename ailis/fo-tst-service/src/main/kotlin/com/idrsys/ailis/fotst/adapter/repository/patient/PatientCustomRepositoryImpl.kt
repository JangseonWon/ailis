package com.idrsys.ailis.fotst.adapter.repository.patient

import com.idrsys.ailis.fotst.adapter.persistence.mapper.toPatientDetail
import com.idrsys.ailis.fotst.adapter.persistence.mapper.toPatientDocumentStatus
import com.idrsys.ailis.fotst.adapter.persistence.mapper.toPatientListInfo
import com.idrsys.ailis.fotst.application.dto.query.PatientDetail
import com.idrsys.ailis.fotst.application.dto.query.PatientDocumentStatusInfo
import com.idrsys.ailis.fotst.application.dto.query.PatientListInfo
import com.idrsys.ailis.fotst.application.dto.request.patient.PatientDocumentSearchParam
import com.idrsys.ailis.fotst.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.fotst.application.required.repository.patient.PatientCustomRepository
import com.idrsys.ailis.fotst.generated.jooq.tables.RbsPatient.RBS_PATIENT
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.Query
import org.jooq.SelectLimitStep
import org.springframework.data.domain.Pageable
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class PatientCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : PatientCustomRepository {

    override suspend fun countPatients(searchParam: PatientSearchParam): Long {
        val conditions = buildConditions(searchParam)

        val query = dslContext.selectCount()
            .from(RBS_PATIENT)
            .where(conditions)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, java.lang.Long::class.java)!!.toLong() }
            .one()
            .awaitSingle()
    }

    override suspend fun countPatientDocumentStatus(searchParam: PatientDocumentSearchParam): Long {
        val conditions = buildPatientDocumentStatusConditions(searchParam)

        val query = dslContext.selectCount()
            .from(RBS_PATIENT)
            .where(conditions)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, java.lang.Long::class.java)!!.toLong() }
            .one()
            .awaitSingle()
    }

    override suspend fun findPatients(
        searchParam: PatientSearchParam,
        pageable: Pageable
    ): List<PatientListInfo> {
        val conditions = buildConditions(searchParam)

        val query = dslContext.selectFrom(RBS_PATIENT)
            .where(conditions)
            .orderBy(RBS_PATIENT.TST_REQ_DT.desc(), RBS_PATIENT.TST_REQ_NO.desc())
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toPatientListInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findPatientDocumentStatus(
        searchParam: PatientDocumentSearchParam,
        pageable: Pageable
    ): List<PatientDocumentStatusInfo> {
        val conditions = buildPatientDocumentStatusConditions(searchParam)

        val query = dslContext.selectFrom(RBS_PATIENT)
            .where(conditions)
            .orderBy(RBS_PATIENT.TST_REQ_DT.desc(), RBS_PATIENT.TST_REQ_NO.desc())
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toPatientDocumentStatus() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findPatientDetailById(id: String): PatientDetail? {
        val query = dslContext.selectFrom(RBS_PATIENT)
            .where(RBS_PATIENT.PATIENT_ID.eq(id))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toPatientDetail() }
            .one()
            .awaitSingleOrNull()
    }

    private fun applyPaging(
        q: SelectLimitStep<out org.jooq.Record>,
        pageable: Pageable
    ): Query {
        return if (pageable.isUnpaged) q else q.limit(pageable.pageSize).offset(pageable.offset)
    }

    private fun buildConditions(searchParam: PatientSearchParam): List<Condition> {
        val conds = mutableListOf<Condition>()
        searchParam.startTstReqDt?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_PATIENT.TST_REQ_DT.ge(LocalDate.parse(it))
        }
        searchParam.endTstReqDt?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_PATIENT.TST_REQ_DT.le(LocalDate.parse(it))
        }
        searchParam.startTstReqNo?.let { conds += RBS_PATIENT.TST_REQ_NO.ge(it) }
        searchParam.endTstReqNo?.let { conds += RBS_PATIENT.TST_REQ_NO.le(it) }
        searchParam.custCd?.takeIf { it.isNotEmpty() }?.let { conds += RBS_PATIENT.CUST_CD.eq(it) }
        searchParam.custCds.takeIf { it.isNotEmpty() }?.let { conds += RBS_PATIENT.CUST_CD.`in`(it) }
        searchParam.patNm?.takeIf { it.isNotBlank() }?.let { conds += RBS_PATIENT.PAT_NM.likeIgnoreCase("%$it%") }
        searchParam.directAcctCd?.takeIf { it.isNotBlank() }?.let { conds += RBS_PATIENT.DIRECT_ACCT_CD.eq(it) }
        searchParam.directAcctCds.takeIf { it.isNotEmpty() }?.let { conds += RBS_PATIENT.DIRECT_ACCT_CD.`in`(it) }
        searchParam.creator?.takeIf { it.isNotBlank() }?.let { conds += RBS_PATIENT.CREATOR.eq(it) }
        searchParam.creators.takeIf { it.isNotEmpty() }?.let { conds += RBS_PATIENT.CREATOR.`in`(it) }
        searchParam.hospChartNo?.takeIf { it.isNotBlank() }?.let { conds += RBS_PATIENT.HOSP_CHART_NO.likeIgnoreCase("%$it%") }
        return conds
    }

    private fun buildPatientDocumentStatusConditions(searchParam: PatientDocumentSearchParam): List<Condition> {
        val conds = mutableListOf<Condition>()
        searchParam.startTstReqDt?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_PATIENT.TST_REQ_DT.ge(LocalDate.parse(it))
        }
        searchParam.endTstReqDt?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_PATIENT.TST_REQ_DT.le(LocalDate.parse(it))
        }
        searchParam.startTstReqNo?.let { conds += RBS_PATIENT.TST_REQ_NO.ge(it) }
        searchParam.endTstReqNo?.let { conds += RBS_PATIENT.TST_REQ_NO.le(it) }
        searchParam.reqRegYn?.let { conds += RBS_PATIENT.REQ_REG_YN.eq(it) }
        searchParam.agmtRegYn?.let { conds += RBS_PATIENT.AGMT_REG_YN.eq(it) }
        searchParam.custCds.takeIf { it.isNotEmpty() }?.let { conds += RBS_PATIENT.CUST_CD.`in`(it) }
        return conds
    }
}
