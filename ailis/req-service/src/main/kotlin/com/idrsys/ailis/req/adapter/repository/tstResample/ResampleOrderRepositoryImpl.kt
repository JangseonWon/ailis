package com.idrsys.ailis.req.adapter.repository.tstResample

import com.idrsys.ailis.req.application.required.repository.tstResample.ResampleOrderRepository
import com.idrsys.ailis.req.generated.jooq.tables.RbsRefItem.RBS_REF_ITEM
import com.idrsys.ailis.req.generated.jooq.tables.RbsTstItem.RBS_TST_ITEM
import com.idrsys.ailis.req.shared.util.ResampleOrigin
import kotlinx.coroutines.reactor.awaitSingle
import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
class ResampleOrderRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : ResampleOrderRepository {

    /**
     * rbs_ref_item(TA0093 = originKey)과 그 의뢰의 rbs_tst_item(tstCd 일치)을 조인해 존재 여부만 본다.
     * originKey 는 Kotlin 에서 만들어 문자열 바인드로 넘기므로 SQL 쪽 형변환이 없다.
     */
    override suspend fun existsResampleOrder(originKey: String, tstCd: String): Boolean {
        val refItem = RBS_REF_ITEM.`as`("rsmp_ref")
        val newItem = RBS_TST_ITEM.`as`("rsmp_new_item")

        val query = dslContext.select(
            DSL.field(
                DSL.exists(
                    DSL.selectOne()
                        .from(refItem)
                        .join(newItem).on(refItem.TST_REQ_DT.eq(newItem.TST_REQ_DT)).and(refItem.TST_REQ_NO.eq(newItem.TST_REQ_NO))
                        .where(refItem.REF_CD.eq(ResampleOrigin.REF_CD))
                        .and(refItem.REF_CONT.eq(originKey))
                        .and(newItem.TST_CD.eq(tstCd))
                )
            )
        )

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, java.lang.Boolean::class.java)!!.booleanValue() }
            .one()
            .awaitSingle()
    }
}
