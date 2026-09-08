package com.idrsys.ailis.req.adapter.repository.geneTmplTst

import com.idrsys.ailis.req.application.required.repository.geneTmplTst.GeneTmplTstCustomRepository
import com.idrsys.ailis.req.generated.jooq.tables.GeneTmplTst.GENE_TMPL_TST
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
class GeneTmplTstCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : GeneTmplTstCustomRepository {

    override suspend fun findTmplCdByTstCd(tstCd: String): String? {
        val query = dslContext.select(GENE_TMPL_TST.TMPL_CD)
            .from(GENE_TMPL_TST)
            .where(GENE_TMPL_TST.TST_CD.eq(tstCd))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get("tmpl_cd", String::class.java) }
            .one()
            .awaitSingleOrNull()
    }
}
