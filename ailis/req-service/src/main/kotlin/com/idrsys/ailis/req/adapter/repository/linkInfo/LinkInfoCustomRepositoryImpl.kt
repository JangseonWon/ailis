package com.idrsys.ailis.req.adapter.repository.linkInfo

import com.idrsys.ailis.req.adapter.persistence.mapper.toLinkInfoListInfo
import com.idrsys.ailis.req.application.dto.query.LinkInfoListInfo
import com.idrsys.ailis.req.application.dto.request.linkInfo.LinkInfoSearchParam
import com.idrsys.ailis.req.application.required.repository.linkInfo.LinkInfoCustomRepository
import com.idrsys.ailis.req.generated.jooq.tables.RupLinkInfo.RUP_LINK_INFO
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.Query
import org.jooq.SelectLimitStep
import org.jooq.impl.DSL
import org.springframework.data.domain.Pageable
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
class LinkInfoCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : LinkInfoCustomRepository {

    override suspend fun countLinkInfos(searchParam: LinkInfoSearchParam): Long {
        val conditions = buildConditions(searchParam)

        val query = dslContext.selectCount()
            .from(RUP_LINK_INFO)
            .where(conditions)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, java.lang.Long::class.java)!!.toLong() }
            .one()
            .awaitSingle()
    }

    override suspend fun findLinkInfos(
        searchParam: LinkInfoSearchParam,
        pageable: Pageable
    ): List<LinkInfoListInfo> {
        val conditions = buildConditions(searchParam)

        val query = dslContext.selectFrom(RUP_LINK_INFO)
            .where(conditions)
            .orderBy(RUP_LINK_INFO.CREATE_DTIME.desc(), RUP_LINK_INFO.REQNO.desc())
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toLinkInfoListInfo() }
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

    private fun buildConditions(searchParam: LinkInfoSearchParam): List<Condition> {
        val conds = mutableListOf<Condition>()

        // Keyword search across 4 fields with OR logic
//        searchParam.keyword?.takeIf { it.isNotBlank() }?.let { keyword ->
//            val keywordPattern = "%$keyword%"
//            conds += DSL.or(
//                RUP_LINK_INFO.PATNM.likeIgnoreCase(keywordPattern),
//                RUP_LINK_INFO.REQNO.likeIgnoreCase(keywordPattern),
//                RUP_LINK_INFO.HOSNO.likeIgnoreCase(keywordPattern),
//                RUP_LINK_INFO.BARCODE.likeIgnoreCase(keywordPattern)
//            )
//        }

        return conds
    }
}
