package com.idrsys.ailis.fotst.adapter.repository.testItemGene

import com.idrsys.ailis.fotst.adapter.persistence.mapper.toFoGeneSimpleInfo
import com.idrsys.ailis.fotst.adapter.persistence.mapper.toGeneDiseaseInfo
import com.idrsys.ailis.fotst.adapter.persistence.mapper.toTestItemGeneSimpleInfo
import com.idrsys.ailis.fotst.adapter.persistence.mapper.toTestItemSimpleInfo
import com.idrsys.ailis.fotst.application.dto.query.FoGeneSimpleInfo
import com.idrsys.ailis.fotst.application.dto.query.GeneDiseaseInfo
import com.idrsys.ailis.fotst.application.dto.query.TestItemGeneSimpleInfo
import com.idrsys.ailis.fotst.application.dto.query.TestItemSimpleInfo
import com.idrsys.ailis.fotst.application.required.repository.testItemGene.TestItemGeneCustomRepository
import com.idrsys.ailis.fotst.generated.jooq.tables.BbsGene.BBS_GENE
import com.idrsys.ailis.fotst.generated.jooq.tables.BtsItem.BTS_ITEM
import com.idrsys.ailis.fotst.generated.jooq.tables.BtsItemGene.BTS_ITEM_GENE
import com.idrsys.ailis.fotst.generated.jooq.tables.GeneDisease.GENE_DISEASE
import com.idrsys.ailis.fotst.generated.jooq.tables.GeneDiseaseRel.GENE_DISEASE_REL
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.SelectLimitStep
import org.jooq.impl.DSL
import org.springframework.data.domain.Pageable
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
class TestItemGeneCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : TestItemGeneCustomRepository {

    override fun findSimpleGenesByTestCd(tstCd: String): Flow<TestItemGeneSimpleInfo> {
        val query = dslContext
            .select(
                BTS_ITEM_GENE.TST_CD,
                BTS_ITEM_GENE.GENE_CD,
                BBS_GENE.GENE_NM,
            )
            .from(BTS_ITEM_GENE)
            .join(BBS_GENE).on(BTS_ITEM_GENE.GENE_CD.eq(BBS_GENE.GENE_CD))
            .where(BTS_ITEM_GENE.TST_CD.eq(tstCd))
            .orderBy(BBS_GENE.SORT_ORDER.asc().nullsLast(), BTS_ITEM_GENE.GENE_CD.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTestItemGeneSimpleInfo() }
            .all()
            .asFlow()
    }

    override suspend fun countFoGenes(keyword: String?): Long {
        val conditions = buildGeneConditions(keyword)

        val countQuery = dslContext
            .selectCount()
            .from(BBS_GENE)
            .where(conditions)

        var sql = databaseClient.sql(countQuery.sql)
        countQuery.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, Long::class.java) ?: 0L }
            .one()
            .awaitSingleOrNull() ?: 0L
    }

    override suspend fun findFoGenes(keyword: String?, pageable: Pageable): List<FoGeneSimpleInfo> {
        val conditions = buildGeneConditions(keyword)

        val relevanceOrder = keyword?.takeIf { it.isNotBlank() }?.let { kw ->
            DSL.case_()
                .`when`(BBS_GENE.GENE_CD.equalIgnoreCase(kw), DSL.inline(1))
                .`when`(BBS_GENE.GENE_CD.likeIgnoreCase("$kw%"), DSL.inline(2))
                .`when`(BBS_GENE.GENE_CD.likeIgnoreCase("%$kw%"), DSL.inline(3))
                .otherwise(DSL.inline(4))
                .asc()
        }

        val query = dslContext
            .select(BBS_GENE.GENE_CD, BBS_GENE.GENE_NM)
            .from(BBS_GENE)
            .where(conditions)
            .orderBy(listOfNotNull(relevanceOrder, BBS_GENE.SORT_ORDER.asc().nullsLast(), BBS_GENE.GENE_CD.asc()))
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toFoGeneSimpleInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override fun findTestsByGeneCd(geneCd: String): Flow<TestItemSimpleInfo> {
        val query = dslContext
            .select(
                BTS_ITEM.TST_CD, BTS_ITEM.TST_NM, BTS_ITEM.INSU_CD,
                BTS_ITEM.TST_DAYWEEK, BTS_ITEM.TST_TATDAY,
                BTS_ITEM.WEB_KOR_YN.`as`("is_open_genome"),
                DSL.`val`(false).`as`("is_open_labs")
            )
            .from(BTS_ITEM_GENE)
            .join(BTS_ITEM).on(BTS_ITEM_GENE.TST_CD.eq(BTS_ITEM.TST_CD))
            .where(BTS_ITEM_GENE.GENE_CD.eq(geneCd))
            .orderBy(BTS_ITEM.TST_CD.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toTestItemSimpleInfo("tst_nm") }
            .all()
            .asFlow()
    }

    override fun findDiseasesByGeneCd(geneCd: String): Flow<GeneDiseaseInfo> {
        val query = dslContext
            .select(GENE_DISEASE.DISEASE_CD, GENE_DISEASE.DISEASE_NM)
            .from(GENE_DISEASE_REL)
            .join(GENE_DISEASE).on(GENE_DISEASE_REL.DISEASE_CD.eq(GENE_DISEASE.DISEASE_CD))
            .where(GENE_DISEASE_REL.GENE_CD.eq(geneCd))
            .orderBy(GENE_DISEASE.DISEASE_CD.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toGeneDiseaseInfo() }
            .all()
            .asFlow()
    }

    private fun buildGeneConditions(keyword: String?): List<Condition> {
        val conds = mutableListOf<Condition>()
        keyword?.takeIf { it.isNotBlank() }?.let {
            conds += BBS_GENE.GENE_CD.likeIgnoreCase("%$it%")
                .or(BBS_GENE.GENE_NM.likeIgnoreCase("%$it%"))
        }
        return conds
    }

    private fun applyPaging(
        q: SelectLimitStep<out org.jooq.Record>,
        pageable: Pageable
    ): org.jooq.Query {
        return if (pageable.isUnpaged) q else q.limit(pageable.pageSize).offset(pageable.offset)
    }
}
