package com.idrsys.ailis.fotst.adapter.repository.testItem

import com.idrsys.ailis.fotst.adapter.persistence.mapper.toStandardCharge
import com.idrsys.ailis.fotst.adapter.persistence.mapper.toTestItem
import com.idrsys.ailis.fotst.adapter.persistence.mapper.toTestItemFoDetailInfo
import com.idrsys.ailis.fotst.adapter.persistence.mapper.toTestItemSimpleInfo
import com.idrsys.ailis.fotst.adapter.persistence.mapper.toTestItemSpecimen
import com.idrsys.ailis.fotst.application.dto.query.TestItemFoDetailInfo
import com.idrsys.ailis.fotst.application.dto.request.testItem.TestItemAutoCompleteParam
import com.idrsys.ailis.fotst.application.dto.request.testItem.TestItemSearchParam
import com.idrsys.ailis.fotst.application.dto.request.gene.TestGeneRequest
import com.idrsys.ailis.fotst.application.dto.request.refItem.TestItemRefRequest
import com.idrsys.ailis.fotst.application.dto.response.RefItemSimple
import com.idrsys.ailis.fotst.application.dto.response.SpecimenSimple
import com.idrsys.ailis.fotst.application.dto.response.TestItemEssentialDocFoResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemEssentialDocListResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemRefItemsResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemRefResponse
import com.idrsys.ailis.fotst.application.dto.query.TestItemSimpleInfo
import com.idrsys.ailis.fotst.application.dto.response.TestItemSimpleResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemSpecimenListResponse
import com.idrsys.ailis.fotst.application.dto.response.TestItemSpecimensResponse
import com.idrsys.ailis.fotst.application.required.repository.testItem.TestItemRepository
import com.idrsys.ailis.fotst.domain.model.StandardCharge
import com.idrsys.ailis.fotst.domain.model.TestGene
import com.idrsys.ailis.fotst.domain.model.TestItem
import com.idrsys.ailis.fotst.domain.model.TestItemSpecimen
import com.idrsys.ailis.fotst.generated.jooq.tables.BbsDeptTstItem.BBS_DEPT_TST_ITEM
import com.idrsys.ailis.fotst.generated.jooq.tables.BbsSpcmCntn.BBS_SPCM_CNTN
import com.idrsys.ailis.fotst.generated.jooq.tables.BbsGene.BBS_GENE
import com.idrsys.ailis.fotst.generated.jooq.tables.BbsSpcm.BBS_SPCM
import com.idrsys.ailis.fotst.generated.jooq.tables.BbsTstRef.BBS_TST_REF
import com.idrsys.ailis.fotst.generated.jooq.tables.BbsTstReqDoc.BBS_TST_REQ_DOC
import com.idrsys.ailis.fotst.generated.jooq.tables.BtsItem.BTS_ITEM
import com.idrsys.ailis.fotst.generated.jooq.tables.BtsItemEstlDoc.BTS_ITEM_ESTL_DOC
import com.idrsys.ailis.fotst.generated.jooq.tables.BtsItemGene.BTS_ITEM_GENE
import com.idrsys.ailis.fotst.generated.jooq.tables.BtsRefItem.BTS_REF_ITEM
import com.idrsys.ailis.fotst.generated.jooq.tables.BtsSpcm.BTS_SPCM
import com.idrsys.ailis.fotst.generated.jooq.tables.BtsStndCharge.BTS_STND_CHARGE
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.SelectLimitStep
import org.jooq.conf.ParamType
import org.jooq.impl.DSL
import org.springframework.data.domain.Pageable
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.time.LocalDateTime

@Repository
class TestItemRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : TestItemRepository {

    override suspend fun findById(tstCd: String): TestItem? {
        val query = dslContext
            .select(BTS_ITEM.fields().toList())
            .from(BTS_ITEM)
            .where(BTS_ITEM.TST_CD.eq(tstCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTestItem() }
            .one()
            .awaitSingleOrNull()
    }

    override fun getItems(searchParam: TestItemSearchParam): Flow<TestItem> {
        var condition: Condition = DSL.trueCondition()

        searchParam.tstLargeCateCd?.takeIf { it.isNotBlank() }?.let {
            condition = condition.and(BTS_ITEM.TST_LARGE_CATE_CD.eq(it))
        }
        searchParam.tstMediumCateCd?.takeIf { it.isNotBlank() }?.let {
            condition = condition.and(BTS_ITEM.TST_MEDIUM_CATE_CD.eq(it))
        }
        searchParam.useYn?.let {
            condition = condition.and(BTS_ITEM.USE_YN.eq(it))
        }

        var selectFrom = dslContext
            .select(BTS_ITEM.fields().toList())
            .from(BTS_ITEM)

        searchParam.deptCd?.takeIf { it.isNotBlank() }?.let { deptCd ->
            selectFrom = selectFrom.innerJoin(BBS_DEPT_TST_ITEM)
                .on(
                    BTS_ITEM.TST_CD.eq(BBS_DEPT_TST_ITEM.TST_CD)
                        .and(BBS_DEPT_TST_ITEM.DEPT_CD.eq(deptCd))
                )
        }

        val query = selectFrom.where(condition).orderBy(BTS_ITEM.TST_CD.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v ->
            sql = if (v != null) sql.bind(i, v) else sql.bindNull(i, String::class.java)
        }

        return sql
            .map { row, _ -> row.toTestItem() }
            .all()
            .asFlow()
    }

    override suspend fun countSimpleItems(searchParam: TestItemSearchParam, lang: String, frgnAcctYn: Boolean): Long {
        val conditions = buildConditions(searchParam, lang, frgnAcctYn)

        val countQuery = dslContext
            .selectCount()
            .from(BTS_ITEM)
            .where(conditions)

        var sql = databaseClient.sql(countQuery.sql)
        countQuery.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, Long::class.java) ?: 0L }
            .one()
            .awaitSingleOrNull() ?: 0L
    }

    override suspend fun findSimpleItems(
        searchParam: TestItemSearchParam,
        pageable: Pageable,
        lang: String,
        frgnAcctYn: Boolean
    ): List<TestItemSimpleInfo> {
        val conditions = buildConditions(searchParam, lang, frgnAcctYn)
        val nameField = if (lang == "en") BTS_ITEM.TST_ENG_NM else BTS_ITEM.TST_NM

        val query = dslContext
            .select(
                BTS_ITEM.TST_CD, nameField, BTS_ITEM.INSU_CD,
                BTS_ITEM.TST_DAYWEEK, BTS_ITEM.TST_TATDAY,
                BTS_ITEM.WEB_KOR_YN.`as`("is_open_genome"),
                DSL.`val`(false).`as`("is_open_labs")
            )
            .from(BTS_ITEM)
            .where(conditions)
            .orderBy(BTS_ITEM.TST_CD.asc())
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTestItemSimpleInfo(nameField.name) }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun countSimpleItemsByTstCds(tstCds: List<String>, searchParam: TestItemSearchParam, lang: String): Long {
        if (tstCds.isEmpty()) return 0L
        val conditions = buildLabsConditions(tstCds, searchParam)
        val countQuery = dslContext.selectCount().from(BTS_ITEM).where(conditions)

        var sql = databaseClient.sql(countQuery.sql)
        countQuery.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, Long::class.java) ?: 0L }
            .one()
            .awaitSingleOrNull() ?: 0L
    }

    override suspend fun findSimpleItemsByTstCds(tstCds: List<String>, searchParam: TestItemSearchParam, pageable: Pageable, lang: String): List<TestItemSimpleInfo> {
        if (tstCds.isEmpty()) return emptyList()
        val conditions = buildLabsConditions(tstCds, searchParam)
        val nameField = if (lang == "en") BTS_ITEM.TST_ENG_NM else BTS_ITEM.TST_NM

        val query = dslContext
            .select(
                BTS_ITEM.TST_CD, nameField, BTS_ITEM.INSU_CD,
                BTS_ITEM.TST_DAYWEEK, BTS_ITEM.TST_TATDAY,
                DSL.`val`(false).`as`("is_open_genome"),
                DSL.`val`(true).`as`("is_open_labs")
            )
            .from(BTS_ITEM)
            .where(conditions)
            .orderBy(BTS_ITEM.TST_CD.asc())
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTestItemSimpleInfo(nameField.name) }
            .all()
            .asFlow()
            .toList()
    }

    private fun buildLabsConditions(tstCds: List<String>, searchParam: TestItemSearchParam): List<Condition> {
        val conds = mutableListOf<Condition>()
        conds += BTS_ITEM.TST_CD.`in`(tstCds)
        conds += BTS_ITEM.USE_YN.eq(true)
        searchParam.tstLargeCateCd?.takeIf { it.isNotBlank() }?.let {
            conds += BTS_ITEM.TST_LARGE_CATE_CD.eq(it)
        }
        searchParam.tstMediumCateCd?.takeIf { it.isNotBlank() }?.let {
            conds += BTS_ITEM.TST_MEDIUM_CATE_CD.eq(it)
        }
        return conds
    }

    private fun applyPaging(
        q: SelectLimitStep<out org.jooq.Record>,
        pageable: Pageable
    ): org.jooq.Query {
        return if (pageable.isUnpaged) q else q.limit(pageable.pageSize).offset(pageable.offset)
    }

    private fun buildConditions(searchParam: TestItemSearchParam, lang: String, frgnAcctYn: Boolean): List<Condition> {
        val conds = mutableListOf<Condition>()
        searchParam.tstLargeCateCd?.takeIf { it.isNotBlank() }?.let {
            conds += BTS_ITEM.TST_LARGE_CATE_CD.eq(it)
        }
        searchParam.tstMediumCateCd?.takeIf { it.isNotBlank() }?.let {
            conds += BTS_ITEM.TST_MEDIUM_CATE_CD.eq(it)
        }
        searchParam.useYn?.let {
            conds += BTS_ITEM.USE_YN.eq(it)
        }
        searchParam.keyword?.takeIf { it.isNotBlank() }?.let {
            conds += BTS_ITEM.TST_NM.likeIgnoreCase("%$it%")
        }
        // 해외 계정은 해외 노출 검사뿐 아니라 국내 노출 검사까지 전체 조회 가능
        conds += if (frgnAcctYn) {
            BTS_ITEM.WEB_ENG_YN.eq(true).or(BTS_ITEM.WEB_KOR_YN.eq(true))
        } else {
            BTS_ITEM.WEB_KOR_YN.eq(true)
        }
        searchParam.allowedTstCds?.takeIf { it.isNotEmpty() }?.let {
            conds += BTS_ITEM.TST_CD.`in`(it)
        }
        return conds
    }

    override fun autoCompleteItems(searchParam: TestItemAutoCompleteParam): Flow<TestItemSimpleResponse> {
        val keyword = "%${searchParam.keyword}%"
        val condition = BTS_ITEM.TST_CD.likeIgnoreCase(keyword).or(BTS_ITEM.TST_NM.likeIgnoreCase(keyword))

        val query = dslContext
            .select(BTS_ITEM.TST_CD, BTS_ITEM.TST_NM)
            .from(BTS_ITEM)
            .where(condition)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v ->
            sql = if (v != null) sql.bind(i, v) else sql.bindNull(i, String::class.java)
        }

        return sql
            .map { row, _ ->
                TestItemSimpleResponse(
                    tstCd = row.get(BTS_ITEM.TST_CD.name, String::class.java)!!,
                    tstNm = row.get(BTS_ITEM.TST_NM.name, String::class.java)!!
                )
            }
            .all()
            .asFlow()
    }

    override fun findSimpleItemByTstCd(tstCds: List<String>): Flow<TestItemSimpleResponse> {
        val conditions = mutableListOf<Condition>()
        tstCds.takeIf { it.isNotEmpty() }?.let {
            conditions.add(BTS_ITEM.TST_CD.`in`(it))
        }

        val query = dslContext
            .select(BTS_ITEM.TST_CD, BTS_ITEM.TST_NM)
            .from(BTS_ITEM)
            .where(conditions)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v ->
            sql = if (v != null) sql.bind(i, v) else sql.bindNull(i, String::class.java)
        }

        return sql
            .map { row, _ ->
                TestItemSimpleResponse(
                    tstCd = row.get(BTS_ITEM.TST_CD.name, String::class.java)!!,
                    tstNm = row.get(BTS_ITEM.TST_NM.name, String::class.java)!!
                )
            }
            .all()
            .asFlow()
    }

    override fun findChargesByTestCd(tstCd: String): Flow<StandardCharge> {
        val query = dslContext
            .select(BTS_STND_CHARGE.fields().toList())
            .from(BTS_STND_CHARGE)
            .where(BTS_STND_CHARGE.TST_CD.eq(tstCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toStandardCharge() }
            .all()
            .asFlow()
    }

    override suspend fun findLatestChargeByTestCdAndDate(tstCd: String, currentDate: LocalDate): StandardCharge? {
        val query = dslContext
            .select(BTS_STND_CHARGE.fields().toList())
            .from(BTS_STND_CHARGE)
            .where(
                BTS_STND_CHARGE.TST_CD.eq(tstCd)
                    .and(BTS_STND_CHARGE.APPLY_START_DT.le(currentDate))
                    .and(BTS_STND_CHARGE.APPLY_END_DT.ge(currentDate))
            )
            .orderBy(BTS_STND_CHARGE.APPLY_END_DT.desc())
            .limit(1)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toStandardCharge() }
            .one()
            .awaitSingleOrNull()
    }

    override fun findSpecimensByTestCd(tstCd: String): Flow<TestItemSpecimen> {
        val query = dslContext
            .select(BTS_SPCM.fields().toList())
            .from(BTS_SPCM)
            .where(BTS_SPCM.TST_CD.eq(tstCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTestItemSpecimen() }
            .all()
            .asFlow()
    }

    override fun getSpecimenDetailsByTestCd(tstCd: String): Flow<TestItemSpecimenListResponse> {
        val query = dslContext
            .select(
                BTS_SPCM.SPCM_ID,
                BTS_SPCM.TST_CD,
                BTS_SPCM.SPCM_CD,
                BBS_SPCM.SPCM_NM,
                BTS_SPCM.SORT_ORDER,
                BTS_SPCM.ESTL_YN,
                BTS_SPCM.CREATOR,
                BTS_SPCM.CREATE_DTIME,
                BTS_SPCM.UPDATER,
                BTS_SPCM.UPDATE_DTIME
            )
            .from(BTS_SPCM)
            .leftJoin(BBS_SPCM).on(BTS_SPCM.SPCM_CD.eq(BBS_SPCM.SPCM_CD))
            .where(BTS_SPCM.TST_CD.eq(tstCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ ->
                TestItemSpecimenListResponse(
                    spcmId = row.get(BTS_SPCM.SPCM_ID.name, String::class.java)!!,
                    tstCd = row.get(BTS_SPCM.TST_CD.name, String::class.java)!!,
                    spcmCd = row.get(BTS_SPCM.SPCM_CD.name, String::class.java)!!,
                    spcmNm = row.get(BBS_SPCM.SPCM_NM.name, String::class.java),
                    sortOrder = row.get(BTS_SPCM.SORT_ORDER.name, Integer::class.java)!!.toInt(),
                    estlYn = row.get(BTS_SPCM.ESTL_YN.name, Boolean::class.java)!!,
                    creator = row.get(BTS_SPCM.CREATOR.name, String::class.java)!!,
                    createDtime = row.get(BTS_SPCM.CREATE_DTIME.name, LocalDateTime::class.java)!!,
                    updater = row.get(BTS_SPCM.UPDATER.name, String::class.java),
                    updateDtime = row.get(BTS_SPCM.UPDATE_DTIME.name, LocalDateTime::class.java)
                )
            }
            .all()
            .asFlow()
    }

    override suspend fun findSpecimensByTstCds(tstCds: List<String>): Flow<TestItemSpecimensResponse> {
        if (tstCds.isEmpty()) return emptyFlow()

        val query = dslContext
            .select(BTS_SPCM.TST_CD, BTS_SPCM.SPCM_CD, BBS_SPCM.SPCM_NM)
            .from(BTS_SPCM)
            .leftJoin(BBS_SPCM).on(BTS_SPCM.SPCM_CD.eq(BBS_SPCM.SPCM_CD))
            .where(BTS_SPCM.TST_CD.`in`(tstCds))
            .orderBy(BTS_SPCM.TST_CD, BTS_SPCM.SORT_ORDER)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v ->
            sql = if (v != null) sql.bind(i, v) else sql.bindNull(i, String::class.java)
        }

        val list = sql
            .map { row, _ ->
                Pair(
                    row.get(BTS_SPCM.TST_CD.name, String::class.java)!!,
                    SpecimenSimple(
                        spcmCd = row.get(BTS_SPCM.SPCM_CD.name, String::class.java)!!,
                        spcmNm = row.get(BBS_SPCM.SPCM_NM.name, String::class.java)
                    )
                )
            }
            .all()
            .collectList()
            .awaitSingleOrNull() ?: emptyList()

        val grouped = list.groupBy({ it.first }, { it.second })

        return flow {
            grouped.forEach { (tstCd, specimens) ->
                emit(TestItemSpecimensResponse(tstCd = tstCd, specimens = specimens))
            }
        }
    }

    override fun findRefItemsByTstCd(searchParam: TestItemRefRequest, lang: String): Flow<TestItemRefResponse> {
        val conditions = mutableListOf<Condition>()

        searchParam.tstCd.takeIf { it.isNotBlank() }?.let {
            conditions.add(BTS_REF_ITEM.TST_CD.eq(it))
        }
        searchParam.refCateCd?.takeIf { it.isNotBlank() }?.let {
            conditions.add(BBS_TST_REF.REF_CATE_CD.eq(it))
        }

        val query = dslContext
            .select(
                BTS_REF_ITEM.REF_ITEM_ID,
                BTS_REF_ITEM.TST_CD,
                BTS_REF_ITEM.REF_CD,
                BBS_TST_REF.REF_CATE_CD,
                BTS_REF_ITEM.SORT_ORDER,
                BBS_TST_REF.REF_NM,
                BBS_TST_REF.REF_ENG_NM,
                BTS_REF_ITEM.ESTL_YN,
                BBS_TST_REF.REF_TYPE,
                BBS_TST_REF.DATA_FORMAT,
                BBS_TST_REF.REF_MIN_VAL,
                BBS_TST_REF.REF_MAX_VAL
            )
            .from(BBS_TST_REF)
            .join(BTS_REF_ITEM).on(BBS_TST_REF.REF_CD.eq(BTS_REF_ITEM.REF_CD))
            .where(conditions)
            .orderBy(BTS_REF_ITEM.SORT_ORDER)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v ->
            sql = if (v != null) sql.bind(i, v) else sql.bindNull(i, String::class.java)
        }

        return sql
            .map { row, _ ->
                TestItemRefResponse(
                    refItemId = row.get(BTS_REF_ITEM.REF_ITEM_ID.name, String::class.java)!!,
                    tstCd = row.get(BTS_REF_ITEM.TST_CD.name, String::class.java)!!,
                    refCd = row.get(BTS_REF_ITEM.REF_CD.name, String::class.java)!!,
                    refCateCd = row.get(BBS_TST_REF.REF_CATE_CD.name, String::class.java),
                    sortOrder = row.get(BTS_REF_ITEM.SORT_ORDER.name, Integer::class.java)?.toInt(),
                    refNm = row.get(BBS_TST_REF.REF_NM.name, String::class.java)!!,
                    refEngNm = row.get(BBS_TST_REF.REF_ENG_NM.name, String::class.java),
                    estlYn = row.get(BTS_REF_ITEM.ESTL_YN.name, Boolean::class.java)!!,
                    refType = row.get(BBS_TST_REF.REF_TYPE.name, String::class.java),
                    dataFormat = row.get(BBS_TST_REF.DATA_FORMAT.name, String::class.java),
                    refMinVal = row.get(BBS_TST_REF.REF_MIN_VAL.name, Integer::class.java)?.toInt(),
                    refMaxVal = row.get(BBS_TST_REF.REF_MAX_VAL.name, Integer::class.java)?.toInt()
                )
            }
            .all()
            .asFlow()
    }

    override suspend fun findRefItemsByTstCds(tstCds: List<String>): Flow<TestItemRefItemsResponse> {
        if (tstCds.isEmpty()) return emptyFlow()

        val query = dslContext
            .select(BTS_REF_ITEM.TST_CD, BTS_REF_ITEM.REF_CD, BBS_TST_REF.REF_NM)
            .from(BTS_REF_ITEM)
            .join(BBS_TST_REF).on(BTS_REF_ITEM.REF_CD.eq(BBS_TST_REF.REF_CD))
            .where(BTS_REF_ITEM.TST_CD.`in`(tstCds))
            .orderBy(BTS_REF_ITEM.TST_CD, BTS_REF_ITEM.SORT_ORDER)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v ->
            sql = if (v != null) sql.bind(i, v) else sql.bindNull(i, String::class.java)
        }

        val list = sql
            .map { row, _ ->
                Pair(
                    row.get(BTS_REF_ITEM.TST_CD.name, String::class.java)!!,
                    RefItemSimple(
                        refCd = row.get(BTS_REF_ITEM.REF_CD.name, String::class.java)!!,
                        refNm = row.get(BBS_TST_REF.REF_NM.name, String::class.java)!!
                    )
                )
            }
            .all()
            .collectList()
            .awaitSingleOrNull() ?: emptyList()

        val grouped = list.groupBy({ it.first }, { it.second })

        return flow {
            grouped.forEach { (tstCd, refItems) ->
                emit(TestItemRefItemsResponse(tstCd = tstCd, refItems = refItems))
            }
        }
    }

    override fun getGenes(request: TestGeneRequest): Flow<TestGene> {
        if (request.geneCd.isBlank() || request.geneCd.length < 3) return emptyFlow()

        val keyword = request.geneCd.uppercase()

        val query = dslContext
            .select(BBS_GENE.fields().toList())
            .from(BBS_GENE)
            .leftJoin(BTS_ITEM_GENE).on(BBS_GENE.GENE_CD.eq(BTS_ITEM_GENE.GENE_CD))
            .and(BTS_ITEM_GENE.TST_CD.eq(request.tstCd))
            .where(BBS_GENE.GENE_CD.like("$keyword%"))
            .and(BTS_ITEM_GENE.GENE_CD.isNull)

        val inlinedSql = query.getSQL(ParamType.INLINED)

        return databaseClient.sql(inlinedSql)
            .map { row, _ ->
                TestGene(
                    geneCd = row.get("gene_cd", String::class.java)!!,
                    geneNm = row.get("gene_nm", String::class.java),
                    sortOrder = row.get("sort_order", Integer::class.java)?.toInt(),
                    creator = row.get("creator", String::class.java)!!,
                    createDtime = row.get("create_dtime", LocalDateTime::class.java)!!,
                    updater = row.get("updater", String::class.java)!!,
                    updateDtime = row.get("update_dtime", LocalDateTime::class.java)!!
                )
            }
            .all()
            .asFlow()
    }

    override suspend fun findFoDetail(tstCd: String, lang: String): TestItemFoDetailInfo? {
        val isEn = lang == "en"
        val tstNmField        = (if (isEn) BTS_ITEM.TST_ENG_NM      else BTS_ITEM.TST_NM).`as`("tst_nm")
        val clncSgnfField     = (if (isEn) BTS_ITEM.ENG_CLNC_SGNF   else BTS_ITEM.CLNC_SGNF).`as`("clnc_sgnf")
        val cautionField      = (if (isEn) BTS_ITEM.TST_ENG_DESC     else BTS_ITEM.TST_DESC).`as`("caution")
        val takeQntyField     = (if (isEn) BTS_SPCM.ENG_TAKE_QNTY   else BTS_SPCM.TAKE_QNTY).`as`("take_qnty")
        val strgMethodField   = (if (isEn) BTS_SPCM.ENG_STRG_METHOD  else BTS_SPCM.STRG_METHOD).`as`("strg_method")
        val spcmStblField     = (if (isEn) BTS_SPCM.ENG_SPCM_STBL   else BTS_SPCM.SPCM_STBL).`as`("spcm_stbl")
        val specimenInfoField = (if (isEn) BTS_SPCM.ENG_DESC         else BTS_SPCM.SPCM_DESC).`as`("specimen_info")
        val cntnNmField       = (if (isEn) BBS_SPCM_CNTN.CNTN_ENG_NM else BBS_SPCM_CNTN.CNTN_NM).`as`("cntn_nm")

        val stndPriceSubquery = DSL.coalesce(
            dslContext
                .select(BTS_STND_CHARGE.STND_PRICE)
                .from(BTS_STND_CHARGE)
                .where(
                    BTS_STND_CHARGE.TST_CD.eq(BTS_ITEM.TST_CD)
                        .and(BTS_STND_CHARGE.APPLY_START_DT.le(DSL.currentLocalDate()))
                        .and(BTS_STND_CHARGE.APPLY_END_DT.ge(DSL.currentLocalDate()))
                )
                .orderBy(BTS_STND_CHARGE.APPLY_START_DT.desc())
                .limit(1)
                .asField<Double>(),
            DSL.`val`(0.0)
        ).`as`("stnd_price")

        val query = dslContext
            .select(
                BTS_ITEM.TST_CD, tstNmField,
                BTS_ITEM.TST_METHOD_CD, BTS_ITEM.TST_DAYWEEK, BTS_ITEM.TST_TATDAY,
                BTS_ITEM.INSU_CD, BTS_ITEM.INSU_CATE_NO, clncSgnfField,
                takeQntyField, strgMethodField, spcmStblField, cautionField,
                specimenInfoField, stndPriceSubquery,
                BBS_SPCM_CNTN.CNTN_FILE_ID, cntnNmField
            )
            .from(BTS_ITEM)
            .leftJoin(BTS_SPCM).on(BTS_ITEM.TST_CD.eq(BTS_SPCM.TST_CD))
            .leftJoin(BBS_SPCM_CNTN).on(BTS_SPCM.SPCM_CNTN_CD.eq(BBS_SPCM_CNTN.SPCM_CNTN_CD))
            .where(BTS_ITEM.TST_CD.eq(tstCd))
            .orderBy(BTS_SPCM.ESTL_YN.desc().nullsLast(), BTS_SPCM.SORT_ORDER.asc().nullsLast())
            .limit(1)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTestItemFoDetailInfo() }
            .one()
            .awaitSingleOrNull()
    }

    override fun findEssentialDocsByTstCd(tstCd: String): Flow<TestItemEssentialDocListResponse> {
        val query = dslContext
            .select(
                BTS_ITEM_ESTL_DOC.ITEM_ESTL_DOC_ID,
                BTS_ITEM_ESTL_DOC.TST_CD,
                BTS_ITEM_ESTL_DOC.DOC_CD,
                BBS_TST_REQ_DOC.DOC_DIV_CD,
                BBS_TST_REQ_DOC.DOC_NM
            )
            .from(BTS_ITEM_ESTL_DOC)
            .join(BBS_TST_REQ_DOC).on(BTS_ITEM_ESTL_DOC.DOC_CD.eq(BBS_TST_REQ_DOC.DOC_CD))
            .where(BTS_ITEM_ESTL_DOC.TST_CD.eq(tstCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ ->
                TestItemEssentialDocListResponse(
                    itemEstlDocId = row.get(BTS_ITEM_ESTL_DOC.ITEM_ESTL_DOC_ID.name, String::class.java)!!,
                    tstCd = row.get(BTS_ITEM_ESTL_DOC.TST_CD.name, String::class.java)!!,
                    docCd = row.get(BTS_ITEM_ESTL_DOC.DOC_CD.name, String::class.java)!!,
                    docDivCd = row.get(BBS_TST_REQ_DOC.DOC_DIV_CD.name, String::class.java)!!,
                    docNm = row.get(BBS_TST_REQ_DOC.DOC_NM.name, String::class.java)!!
                )
            }
            .all()
            .asFlow()
    }

    override fun findFoEssentialDocsByTstCd(tstCd: String): Flow<TestItemEssentialDocFoResponse> {
        val query = dslContext
            .select(
                BTS_ITEM_ESTL_DOC.ITEM_ESTL_DOC_ID,
                BTS_ITEM_ESTL_DOC.DOC_CD,
                BBS_TST_REQ_DOC.DOC_NM,
                BBS_TST_REQ_DOC.DOC_ENG_NM,
                BBS_TST_REQ_DOC.DOC_FILE_ID,
                BBS_TST_REQ_DOC.DOC_ENG_FILE_ID
            )
            .from(BTS_ITEM_ESTL_DOC)
            .join(BBS_TST_REQ_DOC).on(BTS_ITEM_ESTL_DOC.DOC_CD.eq(BBS_TST_REQ_DOC.DOC_CD))
            .where(BTS_ITEM_ESTL_DOC.TST_CD.eq(tstCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ ->
                TestItemEssentialDocFoResponse(
                    itemEstlDocId = row.get(BTS_ITEM_ESTL_DOC.ITEM_ESTL_DOC_ID.name, String::class.java)!!,
                    docCd = row.get(BTS_ITEM_ESTL_DOC.DOC_CD.name, String::class.java)!!,
                    docNm = row.get(BBS_TST_REQ_DOC.DOC_NM.name, String::class.java)!!,
                    docEngNm = row.get(BBS_TST_REQ_DOC.DOC_ENG_NM.name, String::class.java),
                    docFileId = row.get(BBS_TST_REQ_DOC.DOC_FILE_ID.name, String::class.java),
                    docEngFileId = row.get(BBS_TST_REQ_DOC.DOC_ENG_FILE_ID.name, String::class.java)
                )
            }
            .all()
            .asFlow()
    }
}
