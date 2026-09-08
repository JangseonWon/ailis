package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.application.dto.request.bzstnd.BzStndCodeSearchParam
import com.idrsys.ailis.base.application.required.repository.BzStndCodeRepository
import com.idrsys.ailis.base.domain.model.BzStndCode
import com.idrsys.ailis.base.domain.model.BzStndConfType
import com.idrsys.ailis.base.generated.jooq.Tables.CCO_BZ_STND_CD
import io.r2dbc.postgresql.codec.Json
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.springframework.core.convert.converter.Converter
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface BzStndCodeDataRepository : CoroutineCrudRepository<BzStndCode, String>

@Repository
class BzStndCodeRepositoryImpl(
    private val bzStndCodeDataRepository: BzStndCodeDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient,
    private val pgJsonToListBzStndConfTypeConverter: Converter<Json, List<BzStndConfType>>
) : BzStndCodeRepository {
    override suspend fun save(bzStndCode: BzStndCode): BzStndCode {
        return bzStndCodeDataRepository.save(bzStndCode)
    }

    override suspend fun findById(cateCd: String): BzStndCode? {
        return bzStndCodeDataRepository.findById(cateCd)
    }

    override suspend fun existsById(cateCd: String): Boolean {
        return bzStndCodeDataRepository.existsById(cateCd)
    }

    override suspend fun findAll(searchParam: BzStndCodeSearchParam): Flow<BzStndCode> {
        val searchConditions = listOfNotNull(
            searchParam.cateCd?.takeIf { it.isNotBlank() }?.let { CCO_BZ_STND_CD.CATE_CD.likeIgnoreCase("%$it%") },
            searchParam.cateNm?.takeIf { it.isNotBlank() }?.let { CCO_BZ_STND_CD.CATE_NM.likeIgnoreCase("%$it%") },
            searchParam.bizType?.takeIf { it.isNotBlank() }?.let { CCO_BZ_STND_CD.BZ_DIV_CD.likeIgnoreCase("%$it%") },
            searchParam.useYn?.let { CCO_BZ_STND_CD.USE_YN.eq(it) }
        )

        val combinedCondition: Condition = when {
            searchConditions.isEmpty() -> DSL.noCondition()
            else -> searchConditions.reduce { acc, condition -> acc.and(condition) }
        }

        val query = dslContext
            .select(
                CCO_BZ_STND_CD.CATE_CD,
                CCO_BZ_STND_CD.CATE_NM,
                CCO_BZ_STND_CD.BZ_DIV_CD,
                CCO_BZ_STND_CD.CATE_DESC,
                CCO_BZ_STND_CD.CONF_VAL,
                CCO_BZ_STND_CD.USE_YN,
                CCO_BZ_STND_CD.CREATOR,
                CCO_BZ_STND_CD.CREATE_DTIME,
                CCO_BZ_STND_CD.UPDATER,
                CCO_BZ_STND_CD.UPDATE_DTIME
            ).from(CCO_BZ_STND_CD)
            .where(combinedCondition)
            .orderBy(CCO_BZ_STND_CD.CREATE_DTIME.desc())
        var executeSpec = databaseClient.sql(query.sql)

        query.bindValues.forEachIndexed { index, value ->
            executeSpec = executeSpec.bind(index, value)
        }

        return executeSpec
            .fetch()
            .all()
            .map { row -> toStandardCode(row) }
            .asFlow()
    }

    private fun toStandardCode(row: Map<String, Any>): BzStndCode {
        return BzStndCode(
            cateCd = row["cate_cd"] as String,
            cateNm = row["cate_nm"] as String,
            bzDivCd = row["bz_div_cd"] as String,
            cateDesc = row["cate_desc"] as String?,
            confVal = row["conf_val"]?.let {
                pgJsonToListBzStndConfTypeConverter.convert(it as Json)
            },
            useYn = row["use_yn"] as Boolean,
            creator = row["creator"] as String,
            createDtime = row["create_dtime"] as LocalDateTime,
            updater = row["updater"] as String,
            updateDtime = row["update_dtime"] as LocalDateTime
        )
    }
}