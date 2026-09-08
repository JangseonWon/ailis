package com.idrsys.ailis.fotst.adapter.repository.patient

import com.idrsys.ailis.fotst.adapter.persistence.mapper.toFoPatientListInfo
import com.idrsys.ailis.fotst.adapter.persistence.mapper.toFoRefItemDetailInfo
import com.idrsys.ailis.fotst.adapter.persistence.mapper.toFoTstItemDetailInfo
import com.idrsys.ailis.fotst.adapter.persistence.mapper.toFoTstItemListInfo
import com.idrsys.ailis.fotst.application.dto.query.FoPatientListInfo
import com.idrsys.ailis.fotst.application.dto.query.FoRefItemDetailInfo
import com.idrsys.ailis.fotst.application.dto.query.FoTstItemDetailInfo
import com.idrsys.ailis.fotst.application.dto.query.FoTstItemListInfo
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoPatientSearchParam
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.FoTstItemSearchParam
import com.idrsys.ailis.fotst.application.required.repository.patient.FoPatientCustomRepository
import com.idrsys.ailis.fotst.generated.jooq.tables.BbsSpcm.BBS_SPCM
import com.idrsys.ailis.fotst.generated.jooq.tables.BbsTstRef.BBS_TST_REF
import com.idrsys.ailis.fotst.generated.jooq.tables.BtsItem.BTS_ITEM
import com.idrsys.ailis.fotst.generated.jooq.tables.RbsPatient.RBS_PATIENT
import com.idrsys.ailis.fotst.generated.jooq.tables.RbsRefItem.RBS_REF_ITEM
import com.idrsys.ailis.fotst.generated.jooq.tables.RbsTstItem.RBS_TST_ITEM
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.springframework.data.domain.Pageable
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class FoPatientCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : FoPatientCustomRepository {

    override suspend fun countPatients(searchParam: FoPatientSearchParam): Long {
        val query = dslContext.selectCount()
            .from(RBS_PATIENT)
            .where(buildConditions(searchParam))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.get(0, Long::class.java) ?: 0L }
            .one()
            .awaitSingle()
    }

    override suspend fun findPatients(searchParam: FoPatientSearchParam, pageable: Pageable): List<FoPatientListInfo> {
        val query = dslContext.select()
            .from(RBS_PATIENT)
            .where(buildConditions(searchParam))
            .orderBy(RBS_PATIENT.TST_REQ_DT.desc(), RBS_PATIENT.TST_REQ_NO.desc())
            .limit(pageable.pageSize)
            .offset(pageable.offset)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.toFoPatientListInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findTstItemDetails(tstReqDt: LocalDate, tstReqNo: Long): List<FoTstItemDetailInfo> {
        val query = dslContext
            .select(
                RBS_TST_ITEM.TST_ITEM_ID,
                RBS_TST_ITEM.TST_CD,
                BTS_ITEM.TST_NM,
                RBS_TST_ITEM.SPCM_CD,
                BBS_SPCM.SPCM_NM,
                RBS_TST_ITEM.AWB_COM,
                RBS_TST_ITEM.AWB_NO,
                RBS_TST_ITEM.CREATOR,
                RBS_TST_ITEM.CREATE_DTIME,
            )
            .from(RBS_TST_ITEM)
            .join(BTS_ITEM).on(RBS_TST_ITEM.TST_CD.eq(BTS_ITEM.TST_CD))
            .leftJoin(BBS_SPCM).on(RBS_TST_ITEM.SPCM_CD.eq(BBS_SPCM.SPCM_CD))
            .where(
                RBS_TST_ITEM.TST_REQ_DT.eq(tstReqDt),
                RBS_TST_ITEM.TST_REQ_NO.eq(tstReqNo),
            )

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.toFoTstItemDetailInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findRefItemDetails(tstReqDt: LocalDate, tstReqNo: Long): List<FoRefItemDetailInfo> {
        val query = dslContext
            .select(
                RBS_REF_ITEM.REF_CD,
                BBS_TST_REF.REF_NM,
                BBS_TST_REF.REF_ENG_NM,
                RBS_REF_ITEM.REF_CONT,
            )
            .from(RBS_REF_ITEM)
            .join(BBS_TST_REF).on(RBS_REF_ITEM.REF_CD.eq(BBS_TST_REF.REF_CD))
            .where(
                RBS_REF_ITEM.TST_REQ_DT.eq(tstReqDt),
                RBS_REF_ITEM.TST_REQ_NO.eq(tstReqNo),
            )

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.toFoRefItemDetailInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun countTstItems(searchParam: FoTstItemSearchParam): Long {
        val query = dslContext.selectCount()
            .from(RBS_TST_ITEM)
            .join(RBS_PATIENT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .where(buildTstItemConditions(searchParam))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.get(0, Long::class.java) ?: 0L }
            .one()
            .awaitSingle()
    }

    override suspend fun findTstItems(searchParam: FoTstItemSearchParam): List<FoTstItemListInfo> {
        val query = dslContext
            .select(
                RBS_TST_ITEM.TST_ITEM_ID,
                RBS_PATIENT.PATIENT_ID,
                RBS_TST_ITEM.TST_REQ_DT,
                RBS_TST_ITEM.TST_REQ_NO,
                RBS_TST_ITEM.TST_CD,
                BTS_ITEM.TST_NM,
                RBS_TST_ITEM.SPCM_CD,
                BBS_SPCM.SPCM_NM,
                RBS_TST_ITEM.AWB_COM,
                RBS_TST_ITEM.AWB_NO,
                RBS_PATIENT.PAT_NM,
                RBS_PATIENT.PAT_BDAY,
                RBS_PATIENT.TST_REQ_STAT_CD,
                RBS_PATIENT.DIRECT_ACCT_CD,
                RBS_PATIENT.CUST_CD,
            )
            .from(RBS_TST_ITEM)
            .join(RBS_PATIENT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .join(BTS_ITEM).on(RBS_TST_ITEM.TST_CD.eq(BTS_ITEM.TST_CD))
            .leftJoin(BBS_SPCM).on(RBS_TST_ITEM.SPCM_CD.eq(BBS_SPCM.SPCM_CD))
            .where(buildTstItemConditions(searchParam))
            .orderBy(RBS_TST_ITEM.TST_REQ_DT.desc(), RBS_TST_ITEM.TST_REQ_NO.desc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.toFoTstItemListInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun countTstItemsByStatus(searchParam: FoTstItemSearchParam): Map<String, Long> {
        val statCd = RBS_PATIENT.TST_REQ_STAT_CD
        val query = dslContext
            .select(
                DSL.count().`as`("total"),
                DSL.count().filterWhere(statCd.eq("RQST_W")).`as`("pendingApproval"),
                DSL.count().filterWhere(statCd.eq("RQST_S")).`as`("approval"),
                DSL.count().filterWhere(statCd.`in`("RQST_A", "RQST_M", "RQST_R", "RQST_LM")).`as`("inProgress"),
                DSL.count().filterWhere(statCd.`in`("RQST_C", "RQST_F")).`as`("completed"),
            )
            .from(RBS_TST_ITEM)
            .join(RBS_PATIENT).on(
                RBS_TST_ITEM.TST_REQ_DT.eq(RBS_PATIENT.TST_REQ_DT)
                    .and(RBS_TST_ITEM.TST_REQ_NO.eq(RBS_PATIENT.TST_REQ_NO))
            )
            .where(buildTstItemConditions(searchParam))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ ->
            mapOf(
                "total" to (row.get("total", Long::class.java) ?: 0L),
                "pendingApproval" to (row.get("pendingApproval", Long::class.java) ?: 0L),
                "approval" to (row.get("approval", Long::class.java) ?: 0L),
                "inProgress" to (row.get("inProgress", Long::class.java) ?: 0L),
                "completed" to (row.get("completed", Long::class.java) ?: 0L),
            )
        }
            .one()
            .awaitSingle()
    }

    private fun buildTstItemConditions(searchParam: FoTstItemSearchParam): List<Condition> {
        val conditions = mutableListOf<Condition>()
        searchParam.directAcctCd?.let { conditions.add(RBS_PATIENT.DIRECT_ACCT_CD.eq(it)) }
        searchParam.startTstReqDt?.let { conditions.add(RBS_TST_ITEM.TST_REQ_DT.ge(LocalDate.parse(it))) }
        searchParam.endTstReqDt?.let { conditions.add(RBS_TST_ITEM.TST_REQ_DT.le(LocalDate.parse(it))) }
        searchParam.patNm?.let { conditions.add(RBS_PATIENT.PAT_NM.containsIgnoreCase(it)) }
        when {
            !searchParam.tstReqStatCds.isNullOrEmpty() ->
                conditions.add(
                    RBS_PATIENT.TST_REQ_STAT_CD.`in`(
                        searchParam.tstReqStatCds!!.map { DSL.inline(it) }
                    )
                )
            searchParam.tstReqStatCd != null ->
                conditions.add(RBS_PATIENT.TST_REQ_STAT_CD.eq(searchParam.tstReqStatCd))
        }
        return conditions
    }

    private fun buildConditions(searchParam: FoPatientSearchParam): List<Condition> {
        val conditions = mutableListOf<Condition>()
        searchParam.directAcctCd?.let { conditions.add(RBS_PATIENT.DIRECT_ACCT_CD.eq(it)) }
        searchParam.startTstReqNo?.let { conditions.add(RBS_PATIENT.TST_REQ_NO.ge(it)) }
        searchParam.endTstReqNo?.let { conditions.add(RBS_PATIENT.TST_REQ_NO.le(it)) }
        searchParam.startTstReqDt?.let { conditions.add(RBS_PATIENT.TST_REQ_DT.ge(LocalDate.parse(it))) }
        searchParam.endTstReqDt?.let { conditions.add(RBS_PATIENT.TST_REQ_DT.le(LocalDate.parse(it))) }
        searchParam.patNm?.let { conditions.add(RBS_PATIENT.PAT_NM.containsIgnoreCase(it)) }
        searchParam.tstReqStatCd?.let { conditions.add(RBS_PATIENT.TST_REQ_STAT_CD.eq(it)) }
        return conditions
    }
}
