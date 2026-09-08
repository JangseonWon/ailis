package com.idrsys.ailis.req.adapter.repository.tstLinkRst

import com.idrsys.ailis.req.adapter.persistence.mapper.toTstLinkRstInfo
import com.idrsys.ailis.req.application.dto.query.TstLinkRstInfo
import com.idrsys.ailis.req.application.dto.request.tstLinkRst.TstLinkRstSearchParam
import com.idrsys.ailis.req.application.required.repository.tstLinkRst.TstLinkRstCustomRepository
import com.idrsys.ailis.req.generated.jooq.tables.TbsTstLinkRst.TBS_TST_LINK_RST
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
class TstLinkRstCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : TstLinkRstCustomRepository {

    override suspend fun findList(searchParam: TstLinkRstSearchParam): List<TstLinkRstInfo> {
        val conditions = mutableListOf<Condition>()
        searchParam.tstReqDt?.let { conditions.add(TBS_TST_LINK_RST.TST_REQ_DT.eq(it)) }
        searchParam.tstReqNo?.let { conditions.add(TBS_TST_LINK_RST.TST_REQ_NO.eq(it)) }
        searchParam.tstCd?.let { conditions.add(TBS_TST_LINK_RST.TST_CD.eq(it)) }

        val query = dslContext.selectFrom(TBS_TST_LINK_RST)
            .where(DSL.and(conditions))
            .orderBy(TBS_TST_LINK_RST.FILE_NM.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v ->
            sql = if (v != null) sql.bind(i, v) else sql.bindNull(i, String::class.java)
        }

        return sql
            .map { row, _ -> row.toTstLinkRstInfo() }
            .all()
            .asFlow()
            .toList()
    }
}
