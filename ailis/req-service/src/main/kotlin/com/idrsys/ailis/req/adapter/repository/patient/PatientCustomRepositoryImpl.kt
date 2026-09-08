package com.idrsys.ailis.req.adapter.repository.patient

import com.idrsys.ailis.req.adapter.persistence.mapper.*
import com.idrsys.ailis.req.adapter.persistence.mapper.toPatient
import com.idrsys.ailis.req.adapter.persistence.mapper.toPatientDetail
import com.idrsys.ailis.req.adapter.persistence.mapper.toPatientInfo
import com.idrsys.ailis.req.adapter.persistence.mapper.toPatientListInfo
import com.idrsys.ailis.req.adapter.persistence.condition.TstDocConditions
import com.idrsys.ailis.req.application.dto.query.PatientDetail
import com.idrsys.ailis.req.application.dto.query.PatientDocumentStatusInfo
import com.idrsys.ailis.req.application.dto.query.PatientInfo
import com.idrsys.ailis.req.application.dto.query.PatientListInfo
import com.idrsys.ailis.req.application.dto.query.TestRequestExcelInfo
import com.idrsys.ailis.req.application.dto.request.patient.PatientDocumentSearchParam
import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.req.application.required.repository.patient.PatientCustomRepository
import com.idrsys.ailis.req.domain.model.Patient
import com.idrsys.ailis.req.generated.jooq.tables.BbsSpcm.BBS_SPCM
import com.idrsys.ailis.req.generated.jooq.tables.BtsItem.BTS_ITEM
import com.idrsys.ailis.req.generated.jooq.tables.RbsPatient.RBS_PATIENT
import com.idrsys.ailis.req.generated.jooq.tables.RbsTstItem.RBS_TST_ITEM
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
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
import java.time.LocalDate

@Repository
class PatientCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : PatientCustomRepository {

    private val patientSortFieldMap: Map<String, Field<*>> = mapOf(
        "tstReqDt"    to RBS_PATIENT.TST_REQ_DT,
        "tstReqNo"    to RBS_PATIENT.TST_REQ_NO,
        "patNm"       to RBS_PATIENT.PAT_NM,
        "patBday"     to RBS_PATIENT.PAT_BDAY,
        "hospChartNo" to RBS_PATIENT.HOSP_CHART_NO,
        "createDtime" to RBS_PATIENT.CREATE_DTIME,
    )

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
            .join(RBS_TST_ITEM).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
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

        val orderByFields: List<SortField<*>> = if (pageable.sort.isSorted) {
            pageable.sort.mapNotNull { order ->
                patientSortFieldMap[order.property]?.let {
                    if (order.isAscending) it.asc() else it.desc()
                }
            }.ifEmpty { listOf(RBS_PATIENT.TST_REQ_DT.desc(), RBS_PATIENT.TST_REQ_NO.desc()) }
        } else {
            listOf(RBS_PATIENT.TST_REQ_DT.desc(), RBS_PATIENT.TST_REQ_NO.desc())
        }

        val query = dslContext.selectFrom(RBS_PATIENT)
            .where(conditions)
            .orderBy(orderByFields)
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

        val query = dslContext
            .select(
                RBS_PATIENT.TST_REQ_STAT_CD,
                RBS_PATIENT.TST_REQ_DIV_CD,
                RBS_PATIENT.PATIENT_ID,
                RBS_PATIENT.TST_REQ_DT,
                RBS_PATIENT.TST_REQ_NO,
                RBS_PATIENT.CUST_CD,
                RBS_PATIENT.DIRECT_ACCT_CD,
                RBS_PATIENT.DIRECT_ACCT_BAR,
                RBS_PATIENT.PAT_NM,
                RBS_PATIENT.ATCH_FILE_GRUP_ID,
                RBS_PATIENT.REQ_REG_YN,
                RBS_PATIENT.AGMT_REG_YN,
                RBS_TST_ITEM.TST_ITEM_ID,
                RBS_TST_ITEM.TST_CD,
                BTS_ITEM.TST_NM
            )
            .from(RBS_PATIENT)
            .join(RBS_TST_ITEM).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .leftJoin(BTS_ITEM).on(BTS_ITEM.TST_CD.eq(RBS_TST_ITEM.TST_CD))
            .where(conditions)
            .orderBy(RBS_PATIENT.TST_REQ_DT.desc(), RBS_PATIENT.TST_REQ_NO.desc(), RBS_TST_ITEM.TST_CD)
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toPatientDocumentStatus() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findPatientByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): PatientInfo? {
        val query = dslContext.selectFrom(RBS_PATIENT)
            .where(RBS_PATIENT.TST_REQ_DT.eq(tstReqDt).and(RBS_PATIENT.TST_REQ_NO.eq(tstReqNo)))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toPatientInfo() }
            .one()
            .awaitSingleOrNull()
    }

    override suspend fun findPatientEntityByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Patient? {
        val query = dslContext.selectFrom(RBS_PATIENT)
            .where(RBS_PATIENT.TST_REQ_DT.eq(tstReqDt).and(RBS_PATIENT.TST_REQ_NO.eq(tstReqNo)))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toPatient() }
            .one()
            .awaitSingleOrNull()
    }

    override suspend fun findPatientsByTstReqDtAndTstReqNoPairs(
        pairs: List<Pair<LocalDate, Long>>
    ): List<PatientInfo> {
        // Handle empty list edge case
        if (pairs.isEmpty()) {
            return emptyList()
        }

        // Build composite key conditions: (dt1=? AND no1=?) OR (dt2=? AND no2=?) OR ...
        val conditions = pairs.map { (tstReqDt, tstReqNo) ->
            RBS_PATIENT.TST_REQ_DT.eq(tstReqDt).and(RBS_PATIENT.TST_REQ_NO.eq(tstReqNo))
        }

        // Combine with OR using jOOQ's DSL.or()
        val query = dslContext.selectFrom(RBS_PATIENT)
            .where(DSL.or(conditions))

        // Standard parameter binding pattern
        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        // Map results using existing mapper
        return sql
            .map { row, _ -> row.toPatientInfo() }
            .all()
            .asFlow()
            .toList()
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

    private fun buildConditions(searchParam: PatientSearchParam): List<Condition> {
        val conds = mutableListOf<Condition>()
        // 검진의뢰등록 조회조건
        searchParam.startTstReqDt?.takeIf { it.isNotBlank() }?.let {
            val startDate = LocalDate.parse(it)
            conds += RBS_PATIENT.TST_REQ_DT.ge(startDate)
        }
        searchParam.endTstReqDt?.takeIf { it.isNotBlank() }?.let {
            val endDate = LocalDate.parse(it)
            conds += RBS_PATIENT.TST_REQ_DT.le(endDate)
        }
        val startTstReqNo = searchParam.startTstReqNo
        val endTstReqNo = searchParam.endTstReqNo
        if (startTstReqNo != null && endTstReqNo != null) {
            conds += RBS_PATIENT.TST_REQ_NO.ge(startTstReqNo)
            conds += RBS_PATIENT.TST_REQ_NO.le(endTstReqNo)
        } else if (startTstReqNo != null) {
            conds += RBS_PATIENT.TST_REQ_NO.eq(startTstReqNo)
        } else if (endTstReqNo != null) {
            conds += RBS_PATIENT.TST_REQ_NO.le(endTstReqNo)
        }
        searchParam.custCd?.takeIf { it.isNotEmpty() }?.let {
            conds += RBS_PATIENT.CUST_CD.eq(it)
        }
        searchParam.custCds.takeIf { it.isNotEmpty() }?.let {
            conds += RBS_PATIENT.CUST_CD.`in`(it)
        }
        searchParam.patNm?.takeIf { it.isNotBlank() }?.let { conds += RBS_PATIENT.PAT_NM.likeIgnoreCase("%$it%") }
        // 검진의뢰조회 조회조건 추가
        searchParam.directAcctCd?.takeIf { it.isNotBlank() }?.let { conds += RBS_PATIENT.DIRECT_ACCT_CD.eq(it) }
        searchParam.directAcctCds.takeIf { it.isNotEmpty() }?.let { conds += RBS_PATIENT.DIRECT_ACCT_CD.`in`(it) }
        searchParam.creator?.takeIf { it.isNotBlank() }?.let { conds += RBS_PATIENT.CREATOR.eq(it) }
        searchParam.creators.takeIf { it.isNotEmpty() }?.let { conds += RBS_PATIENT.CREATOR.`in`(it) }
        searchParam.hospChartNo?.takeIf { it.isNotBlank() }?.let { keyword -> conds += RBS_PATIENT.HOSP_CHART_NO.likeIgnoreCase("%$keyword%") }
        searchParam.useYn?.let { conds += RBS_PATIENT.USE_YN.eq(it) }
        return conds
    }

    private fun buildPatientDocumentStatusConditions(searchParam: PatientDocumentSearchParam): List<Condition> {
        val conds = mutableListOf<Condition>()
        // 동의서 의뢰서 조회 조건
        searchParam.startTstReqDt?.takeIf { it.isNotBlank() }?.let {
            val startDate = LocalDate.parse(it)
            conds += RBS_PATIENT.TST_REQ_DT.ge(startDate)
        }
        searchParam.endTstReqDt?.takeIf { it.isNotBlank() }?.let {
            val endDate = LocalDate.parse(it)
            conds += RBS_PATIENT.TST_REQ_DT.le(endDate)
        }
        val startTstReqNo = searchParam.startTstReqNo
        val endTstReqNo = searchParam.endTstReqNo
        if (startTstReqNo != null && endTstReqNo != null) {
            conds += RBS_PATIENT.TST_REQ_NO.ge(startTstReqNo)
            conds += RBS_PATIENT.TST_REQ_NO.le(endTstReqNo)
        } else if (startTstReqNo != null) {
            conds += RBS_PATIENT.TST_REQ_NO.eq(startTstReqNo)
        } else if (endTstReqNo != null) {
            conds += RBS_PATIENT.TST_REQ_NO.le(endTstReqNo)
        }
        // 의뢰서/동의서 "도착 / 미도착" 판정.
        //
        // rbs_patient.req_reg_yn / agmt_reg_yn 플래그를 쓰지 않고 tst_scm.rbs_tst_doc 존재 여부로 본다.
        // 그 플래그는 i-MED 수신·FO 저장·BO 저장이 각자 갱신해서 S3 매핑 상태와 어긋난다.
        // 목록에 보이는 문서와 검색 결과가 일치해야 하므로 판정 기준을 하나로 맞췄다.
        //
        // 통합문서(TST_REQ_DOC_12)는 의뢰서·동의서 양쪽에 모두 포함된다(TstDocConditions 참고).
        searchParam.reqRegYn?.let { arrived ->
            val exists = TstDocConditions.requestFormExists(RBS_PATIENT.TST_REQ_DT, RBS_PATIENT.TST_REQ_NO)
            conds += if (arrived) exists else DSL.not(exists)
        }
        searchParam.agmtRegYn?.let { arrived ->
            val exists = TstDocConditions.consentFormExists(RBS_PATIENT.TST_REQ_DT, RBS_PATIENT.TST_REQ_NO)
            conds += if (arrived) exists else DSL.not(exists)
        }
        searchParam.patNm?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_PATIENT.PAT_NM.likeIgnoreCase("%$it%")
        }
        searchParam.tstCd?.takeIf { it.isNotBlank() }?.let {
            conds += RBS_TST_ITEM.TST_CD.eq(it)
        }
        searchParam.custCds.takeIf { it.isNotEmpty() }?.let {
            conds += RBS_PATIENT.CUST_CD.`in`(it)
        }

        return conds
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

    override suspend fun findPatientsByIds(ids: List<String>): List<PatientInfo> {
        if (ids.isEmpty()) return emptyList()
        val query = dslContext.selectFrom(RBS_PATIENT)
            .where(RBS_PATIENT.PATIENT_ID.`in`(ids.map { DSL.inline(it) }))
            .orderBy(RBS_PATIENT.TST_REQ_DT, RBS_PATIENT.TST_REQ_NO)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toPatientInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findSpecimenNamesByPatientIds(ids: List<String>): Map<String, String> {
        if (ids.isEmpty()) return emptyMap()
        val query = dslContext
            .select(RBS_PATIENT.PATIENT_ID, BBS_SPCM.SPCM_NM)
            .from(RBS_PATIENT)
            .join(RBS_TST_ITEM).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .join(BBS_SPCM).on(BBS_SPCM.SPCM_CD.eq(RBS_TST_ITEM.SPCM_CD))
            .where(RBS_PATIENT.PATIENT_ID.`in`(ids.map { DSL.inline(it) }))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ ->
                row.get("patient_id", String::class.java)!! to
                (row.get("spcm_nm", String::class.java) ?: "")
            }
            .all().asFlow().toList()
            .groupBy({ it.first }, { it.second })
            .mapValues { (_, names) -> names.distinct().filter { it.isNotBlank() }.joinToString("/") }
    }

    override suspend fun findPatientsWithTstItems(
        searchParam: PatientSearchParam
    ): List<TestRequestExcelInfo> {
        val conditions = buildConditions(searchParam)

        val query = dslContext
            .select(
                RBS_PATIENT.TST_REQ_STAT_CD,
                RBS_PATIENT.TST_REQ_DT,
                RBS_PATIENT.TST_REQ_NO,
                RBS_PATIENT.PAT_NM,
                RBS_PATIENT.PAT_BDAY,
                RBS_PATIENT.HOSP_CHART_NO,
                RBS_PATIENT.DIRECT_ACCT_CD,
                RBS_PATIENT.CUST_CD,
                RBS_TST_ITEM.TST_CD,
                RBS_TST_ITEM.SPCM_CD,
                BTS_ITEM.TST_NM
            )
            .from(RBS_PATIENT)
            .join(RBS_TST_ITEM).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .leftJoin(BTS_ITEM).on(BTS_ITEM.TST_CD.eq(RBS_TST_ITEM.TST_CD))
            .where(conditions)
            .orderBy(RBS_PATIENT.TST_REQ_DT.desc(), RBS_PATIENT.TST_REQ_NO.desc(), RBS_TST_ITEM.TST_CD)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTestRequestExcelInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun existByRequestCd(reqDt: LocalDate, reqNo: Long): Boolean {
        val query = dslContext.selectCount()
            .from(RBS_PATIENT)
            .where(RBS_PATIENT.TST_REQ_DT.eq(reqDt)).and(RBS_PATIENT.TST_REQ_NO.eq(reqNo))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        val count = sql
            .map { row, _ -> row.get(0, java.lang.Long::class.java)!!.toLong() }
            .one()
            .awaitSingle()

        return count > 0
    }
}