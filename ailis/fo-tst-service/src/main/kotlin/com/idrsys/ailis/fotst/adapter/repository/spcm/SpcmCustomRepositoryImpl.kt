package com.idrsys.ailis.fotst.adapter.repository.spcm

import com.idrsys.ailis.fotst.application.required.repository.spcm.SpcmCustomRepository
import com.idrsys.ailis.fotst.generated.jooq.tables.BtsSpcm.BTS_SPCM
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
class SpcmCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : SpcmCustomRepository {

    override suspend fun findRepresentativeSpcmCdByTstCd(tstCd: String): String? {
        val query = dslContext.select(BTS_SPCM.SPCM_CD)
            .from(BTS_SPCM)
            .where(BTS_SPCM.TST_CD.eq(tstCd))
            .and(BTS_SPCM.SORT_ORDER.eq(0))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.get("spcm_cd", String::class.java) }
            .one()
            .awaitSingleOrNull()
    }
}
