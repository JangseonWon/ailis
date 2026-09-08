package com.idrsys.ailis.req.adapter.repository.labsTstAttrCd

import com.idrsys.ailis.req.application.required.external.LabsCodeListItem
import com.idrsys.ailis.req.application.required.repository.labsTstAttrCd.LabsTstAttrCdRepository
import com.idrsys.ailis.req.generated.jooq.tables.BtsLabsTstAttrCd.BTS_LABS_TST_ATTR_CD
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.OffsetDateTime

@Repository
class LabsTstAttrCdRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : LabsTstAttrCdRepository {

    override suspend fun deleteAll(): Int {
        val query = dslContext.deleteFrom(BTS_LABS_TST_ATTR_CD)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.fetch().rowsUpdated().awaitSingle().toInt()
    }

    override suspend fun insertAll(items: List<LabsCodeListItem>): Int {
        val now = OffsetDateTime.now()
        var count = 0

        for (item in items) {
            val query = dslContext.insertInto(BTS_LABS_TST_ATTR_CD)
                .set(BTS_LABS_TST_ATTR_CD.ITEMCD, item.itemcd)
                .set(BTS_LABS_TST_ATTR_CD.ITEMNAME, item.itemname)
                .set(BTS_LABS_TST_ATTR_CD.CSTCD, item.cstcd)
                .set(BTS_LABS_TST_ATTR_CD.TYPECODE, item.typecode)
                .set(BTS_LABS_TST_ATTR_CD.TYPENAME, item.typename)
                .set(BTS_LABS_TST_ATTR_CD.SYNC_DT, now)

            var sql = databaseClient.sql(query.sql)
            query.bindValues.forEachIndexed { i, v ->
                sql = if (v != null) sql.bind(i, v) else sql.bindNull(i, String::class.java)
            }

            sql.fetch().rowsUpdated().awaitSingle()
            count++
        }

        return count
    }
}
