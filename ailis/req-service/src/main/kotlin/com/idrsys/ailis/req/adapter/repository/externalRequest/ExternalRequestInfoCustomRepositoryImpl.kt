package com.idrsys.ailis.req.adapter.repository.externalRequest

import com.idrsys.ailis.req.adapter.persistence.mapper.toExternalRequestInfo
import com.idrsys.ailis.req.adapter.persistence.mapper.toExternalRequestInfoListInfo
import com.idrsys.ailis.req.adapter.persistence.mapper.toPatientTstItemForStgInfo
import com.idrsys.ailis.req.application.dto.query.ExternalRequestListInfo
import com.idrsys.ailis.req.application.dto.query.PatientTstItemForStgInfo
import com.idrsys.ailis.req.application.dto.request.linkInfo.ApiRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.linkInfo.ExternalRequestSearchParam
import com.idrsys.ailis.req.application.required.repository.externalRequest.ExternalRequestCustomRepository
import com.idrsys.ailis.req.domain.model.ExternalRequestInfo
import com.idrsys.ailis.req.generated.jooq.tables.RbsPatient.RBS_PATIENT
import com.idrsys.ailis.req.generated.jooq.tables.RbsTstItem.RBS_TST_ITEM
import com.idrsys.ailis.req.generated.jooq.Tables.RUP_API_REQ_STG
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.Query
import org.jooq.SelectLimitStep
import org.springframework.data.domain.Pageable
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.r2dbc.core.awaitOneOrNull
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.OffsetDateTime

@Repository
class ExternalRequestInfoCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : ExternalRequestCustomRepository {
    override suspend fun findCustTstReqNo(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): Triple<String?, String?, String?>? {
        val query = dslContext.select(RUP_API_REQ_STG.CUST_TST_REQ_NO, RUP_API_REQ_STG.CUST_TST_CD, RUP_API_REQ_STG.CUST_CD)
            .from(RUP_API_REQ_STG)
            .where(RUP_API_REQ_STG.TST_REQ_DT.eq(tstReqDt))
            .and(RUP_API_REQ_STG.TST_REQ_NO.eq(tstReqNo))
            .and(RUP_API_REQ_STG.TST_CD.eq(tstCd))
            .limit(1)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ ->
                Triple(
                    row.get("cust_tst_req_no", String::class.java),
                    row.get("cust_tst_cd", String::class.java),
                    row.get("cust_cd", String::class.java)
                )
            }
            .awaitOneOrNull()
    }

    override suspend fun findExternalApiRequest(custCd: String, tstReqDt: LocalDate, tstReqNo: Long): ExternalRequestInfo? {
        val query = dslContext.selectFrom(RUP_API_REQ_STG)
            .where(RUP_API_REQ_STG.CUST_CD.eq(custCd)
                .and(RUP_API_REQ_STG.TST_REQ_DT.eq(tstReqDt)).and(RUP_API_REQ_STG.TST_REQ_NO.eq(tstReqNo))
            )

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toExternalRequestInfo() }
            .awaitOneOrNull()
    }

    override suspend fun findExternalRequestDetail(custCd: String, custTstCd: String, custTstReqNo: String): ExternalRequestInfo? {
        val query = dslContext.selectFrom(RUP_API_REQ_STG)
            .where(
                RUP_API_REQ_STG.CUST_CD.eq(custCd)
                    .and(RUP_API_REQ_STG.CUST_TST_CD.eq(custTstCd))
                    .and(RUP_API_REQ_STG.CUST_TST_REQ_NO.eq(custTstReqNo))
            )

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toExternalRequestInfo() }
            .awaitOneOrNull()
    }

    override suspend fun findLatestByCustCdAndCustTstReqNo(custCd: String, custTstReqNo: String): ExternalRequestInfo? {
        val query = dslContext.selectFrom(RUP_API_REQ_STG)
            .where(
                RUP_API_REQ_STG.CUST_CD.eq(custCd)
                    .and(RUP_API_REQ_STG.CUST_TST_REQ_NO.eq(custTstReqNo))
            )
            .orderBy(
                RUP_API_REQ_STG.TST_REQ_DT.desc(),
                RUP_API_REQ_STG.TST_REQ_NO.desc(),
                RUP_API_REQ_STG.CREATE_DTIME.desc()
            )
            .limit(1)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toExternalRequestInfo() }
            .awaitOneOrNull()
    }

    override suspend fun findExternalRequestData(custCd: String, custTstCd: String, custTstReqNo: String): ExternalRequestInfo? {
        val query = dslContext.selectFrom(RUP_API_REQ_STG)
            .where(RUP_API_REQ_STG.CUST_TST_CD.eq(custTstCd)
                .and(RUP_API_REQ_STG.DIRECT_ACCT_CD.eq(custCd))
                .and(RUP_API_REQ_STG.CUST_TST_REQ_NO.eq(custTstReqNo)))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toExternalRequestInfo() }
            .awaitOneOrNull()
    }

    override suspend fun findExternalRequestDataByTstCd(custCd: String, tstCd: String, custTstReqNo: String): ExternalRequestInfo? {
        val query = dslContext.selectFrom(RUP_API_REQ_STG)
            .where(RUP_API_REQ_STG.TST_CD.eq(tstCd)
                .and(RUP_API_REQ_STG.DIRECT_ACCT_CD.eq(custCd))
                .and(RUP_API_REQ_STG.CUST_TST_REQ_NO.eq(custTstReqNo)))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toExternalRequestInfo() }
            .awaitOneOrNull()
    }

    override suspend fun findExternalRequestDetailList(searchParam: ApiRequestSearchParam): List<ExternalRequestInfo> {
        val conditions = mutableListOf<Condition>()
        conditions.add(RUP_API_REQ_STG.TST_REQ_DT.between(searchParam.requestDataFrom, searchParam.requestDataTo))

        // api 검색 조건
        searchParam.sample?.serial?.takeIf { it.isNotBlank() }?.let { conditions.add(RUP_API_REQ_STG.CUST_TST_REQ_NO.eq(it)) }
        searchParam.service?.serial?.takeIf { it.isNotBlank() }?.let { conditions.add(RUP_API_REQ_STG.CUST_TST_CD.eq(it)) }
        searchParam.organization?.serial?.takeIf { it.isNotBlank() }?.let { conditions.add(RUP_API_REQ_STG.CUST_CD.eq(it)) }
        searchParam.patient?.serial?.takeIf { it.isNotBlank() }?.let { conditions.add(RUP_API_REQ_STG.HOSP_CHART_NO.eq(it)) }
        searchParam.patient?.name?.takeIf { it.isNotBlank() }?.let { conditions.add(RUP_API_REQ_STG.PAT_NM.eq(it)) }

        // 웹 검색 조건
        searchParam.custCd?.takeIf { it.isNotBlank() }?.let { conditions.add(RUP_API_REQ_STG.CUST_CD.eq(it)) }
        searchParam.custNm?.takeIf { it.isNotBlank() }?.let { conditions.add(RUP_API_REQ_STG.CUST_NM.eq(it)) }
        searchParam.rgstCd?.takeIf { it.isNotBlank() }?.let { conditions.add(RUP_API_REQ_STG.RGST_CD.eq(it)) }

        val query = dslContext.selectFrom(RUP_API_REQ_STG)
            .where(conditions)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toExternalRequestInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun countExternalRequestInfos(searchParam: ExternalRequestSearchParam): Long {
        val conditions = buildConditions(searchParam)

        val query = dslContext.selectCount()
            .from(RUP_API_REQ_STG)
            .where(conditions)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, java.lang.Long::class.java)!!.toLong() }
            .one()
            .awaitSingle()
    }

    override suspend fun countExternalRequestByCustCd(custCd: String): Int {
        val query = dslContext.selectCount()
            .from(RUP_API_REQ_STG)
            .where(RUP_API_REQ_STG.CUST_CD.eq(custCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, java.lang.Long::class.java)!!.toInt() }
            .one()
            .awaitSingle()
    }

    override suspend fun findExternalRequestInfos(searchParam: ExternalRequestSearchParam, pageable: Pageable): List<ExternalRequestListInfo> {
        val conditions = buildConditions(searchParam)

        val query = dslContext.selectFrom(RUP_API_REQ_STG)
            .where(conditions)
            .orderBy(RUP_API_REQ_STG.TST_REQ_DT.desc(), RUP_API_REQ_STG.TST_REQ_NO.desc())
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toExternalRequestInfoListInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findExternalRequestInfosAll(searchParam: ExternalRequestSearchParam): List<ExternalRequestListInfo> {
        val conditions = buildConditions(searchParam)

        val query = dslContext.selectFrom(RUP_API_REQ_STG)
            .where(conditions)
            .orderBy(RUP_API_REQ_STG.TST_REQ_DT.desc(), RUP_API_REQ_STG.TST_REQ_NO.desc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toExternalRequestInfoListInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findExternalRequestByIds(ids: List<String>): List<ExternalRequestInfo> {
        val query = dslContext.selectFrom(RUP_API_REQ_STG)
            .where(RUP_API_REQ_STG.API_REQ_STG_ID.`in`(ids))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toExternalRequestInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun updateRegistrationStatus(apiReqStgId: String, now: LocalDateTime): Int {
        val query = dslContext.update(RUP_API_REQ_STG)
            .set(RUP_API_REQ_STG.REGIST_DTIME, now)
            .set(RUP_API_REQ_STG.UPDATE_DTIME, now)
            .where(RUP_API_REQ_STG.API_REQ_STG_ID.eq(apiReqStgId))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun deleteExternalRequestByCustCd(custCd: String, tstCd: String, tstReqNo: String): Int {
        val query = dslContext.deleteFrom(RUP_API_REQ_STG)
            .where(RUP_API_REQ_STG.CUST_CD.eq(custCd)
                .and(RUP_API_REQ_STG.CUST_TST_CD.eq(tstCd))
                .and(RUP_API_REQ_STG.CUST_TST_REQ_NO.eq(tstReqNo))
            )

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun updateReqCanYn(custCd: String, custTstCd: String, custTstReqNo: String): Int {
        val now = LocalDateTime.now()
        val query = dslContext.update(RUP_API_REQ_STG)
            .set(RUP_API_REQ_STG.REQ_CAN_YN, true)
            .set(RUP_API_REQ_STG.UPDATE_DTIME, now)
            .where(
                RUP_API_REQ_STG.CUST_CD.eq(custCd)
                    .and(RUP_API_REQ_STG.CUST_TST_CD.eq(custTstCd))
                    .and(RUP_API_REQ_STG.CUST_TST_REQ_NO.eq(custTstReqNo))
            )

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun findPatientWithTstItem(directAcctCd: String, directAcctBar: String, tstCd: String): PatientTstItemForStgInfo? {
        val query = dslContext.select(
            RBS_PATIENT.TST_REQ_DT,
            RBS_PATIENT.TST_REQ_NO,
            RBS_PATIENT.DIRECT_ACCT_CD,
            RBS_PATIENT.CUST_CD,
            RBS_PATIENT.DIRECT_ACCT_BAR,
            RBS_PATIENT.PAT_NM,
            RBS_PATIENT.HOSP_CHART_NO,
            RBS_PATIENT.PAT_GENDER_CD,
            RBS_PATIENT.PAT_AGE,
            RBS_PATIENT.PAT_BDAY,
            RBS_PATIENT.MEDI_SBJT_NM,
            RBS_PATIENT.DR_NM,
            RBS_PATIENT.SIK_ROOM,
            RBS_PATIENT.MEMO,
            RBS_PATIENT.SPCM_TAKE_DT,
            RBS_TST_ITEM.TST_CD,
            RBS_TST_ITEM.SPCM_CD,
        )
            .from(RBS_PATIENT)
            .innerJoin(RBS_TST_ITEM).on(
                RBS_PATIENT.TST_REQ_DT.eq(RBS_TST_ITEM.TST_REQ_DT)
                    .and(RBS_PATIENT.TST_REQ_NO.eq(RBS_TST_ITEM.TST_REQ_NO))
            )
            .where(
                RBS_PATIENT.DIRECT_ACCT_CD.eq(directAcctCd)
                    .and(RBS_PATIENT.DIRECT_ACCT_BAR.eq(directAcctBar))
                    .and(RBS_TST_ITEM.TST_CD.eq(tstCd))
                    .and(RBS_PATIENT.USE_YN.eq(true))
            )
            .limit(1)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toPatientTstItemForStgInfo() }
            .awaitOneOrNull()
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

    private fun buildConditions(searchParam: ExternalRequestSearchParam): List<Condition> {
        val conds = mutableListOf<Condition>()

        searchParam.startTstReqDt?.takeIf { it.isNotBlank() }?.let {
            val startDt = runCatching { OffsetDateTime.parse(it).toLocalDate() }.getOrElse { _ -> LocalDate.parse(it) }
            conds.add(RUP_API_REQ_STG.REGIST_DTIME.ge(startDt.atStartOfDay()))
        }

        searchParam.endTstReqDt?.takeIf { it.isNotBlank() }?.let {
            val endDt = runCatching { OffsetDateTime.parse(it).toLocalDate() }.getOrElse { _ -> LocalDate.parse(it) }
            conds.add(RUP_API_REQ_STG.REGIST_DTIME.le(endDt.atTime(LocalTime.MAX)))
        }

        searchParam.custCd?.takeIf { it.isNotBlank() }?.let {
            conds.add(RUP_API_REQ_STG.CUST_CD.eq(it))
        }

        searchParam.custNm?.takeIf { it.isNotBlank() }?.let {
            conds.add(RUP_API_REQ_STG.CUST_NM.contains(it))
        }

        searchParam.directAcctCd?.takeIf { it.isNotBlank() }?.let {
            conds.add(RUP_API_REQ_STG.DIRECT_ACCT_CD.eq(it))
        }

        searchParam.rgstCd?.takeIf { it.isNotBlank() }?.let {
            conds.add(RUP_API_REQ_STG.RGST_CD.eq(it))
        }

        searchParam.isRegistered?.let { isRegistered ->
            if (isRegistered) {
                conds.add(RUP_API_REQ_STG.REGIST_DTIME.isNotNull)
            } else {
                conds.add(RUP_API_REQ_STG.REGIST_DTIME.isNull)
            }
        }

        return conds
    }

    override suspend fun findActiveTstCdsByCustTstReqNo(custCd: String, custTstReqNo: String): Set<String> {
        val query = dslContext.select(RUP_API_REQ_STG.TST_CD)
            .from(RUP_API_REQ_STG)
            .where(
                RUP_API_REQ_STG.CUST_CD.eq(custCd)
                    .and(RUP_API_REQ_STG.CUST_TST_REQ_NO.eq(custTstReqNo))
                    .and(
                        RUP_API_REQ_STG.REQ_CAN_YN.isNull
                            .or(RUP_API_REQ_STG.REQ_CAN_YN.eq(false))
                    )
            )

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get("tst_cd", String::class.java)!! }
            .all()
            .asFlow()
            .toList()
            .toSet()
    }
}
