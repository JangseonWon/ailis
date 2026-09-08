package com.idrsys.ailis.fotst.adapter.repository.testCategory

import com.idrsys.ailis.fotst.adapter.persistence.mapper.toTestCategoryInfo
import com.idrsys.ailis.fotst.application.dto.query.TestCategoryInfo
import com.idrsys.ailis.fotst.application.dto.request.testCategory.TestCategorySearchParam
import com.idrsys.ailis.fotst.application.required.repository.testCategory.TestCategoryCustomRepository
import com.idrsys.ailis.fotst.generated.jooq.tables.BbsTstCate.BBS_TST_CATE
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import org.jooq.Condition
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
class TestCategoryCustomRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : TestCategoryCustomRepository {

    override fun findCategories(searchParam: TestCategorySearchParam): Flow<TestCategoryInfo> {
        val conditions = mutableListOf<Condition>()
        searchParam.largeCateCd?.let { conditions.add(BBS_TST_CATE.TST_LARGE_CATE_CD.eq(it)) }
        searchParam.useYn?.let { conditions.add(BBS_TST_CATE.USE_YN.eq(it)) }

        val query = dslContext
            .select(
                BBS_TST_CATE.TST_CATE_ID,
                BBS_TST_CATE.TST_LARGE_CATE_CD,
                BBS_TST_CATE.TST_MEDIUM_CATE_CD,
                BBS_TST_CATE.CATE_NM,
                BBS_TST_CATE.CATE_ABBR_NM,
                BBS_TST_CATE.CATE_ENG_NM,
                BBS_TST_CATE.CATE_ENG_ABBR_NM,
                BBS_TST_CATE.USE_YN,
                BBS_TST_CATE.SORT_ORDER
            )
            .from(BBS_TST_CATE)
            .where(conditions)
            .orderBy(BBS_TST_CATE.TST_LARGE_CATE_CD.asc(), BBS_TST_CATE.SORT_ORDER.asc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.toTestCategoryInfo() }.all().asFlow()
    }
}
