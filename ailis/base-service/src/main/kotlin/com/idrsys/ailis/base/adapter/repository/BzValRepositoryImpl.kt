package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.application.dto.request.bzval.BzValSearchParam
import com.idrsys.ailis.base.application.dto.response.BzValResponse
import com.idrsys.ailis.base.application.required.repository.BzValRepository
import com.idrsys.ailis.base.domain.model.BzVal
import com.idrsys.ailis.base.generated.jooq.tables.CcoBzVal.CCO_BZ_VAL
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitSingle
import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.springframework.data.domain.Pageable
import org.springframework.data.r2dbc.core.R2dbcEntityTemplate
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface CcoBzValDataRepository : CoroutineCrudRepository<BzVal, String>

@Repository
class BzValRepositoryImpl(
    private val r2dbcEntityTemplate: R2dbcEntityTemplate,
    private val ccoBzValDataRepository: CcoBzValDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : BzValRepository {

    override suspend fun save(bzVal: BzVal): BzVal {
        return ccoBzValDataRepository.save(bzVal)
    }

    override suspend fun findById(bzValId: String): BzVal? {
        return ccoBzValDataRepository.findById(bzValId)
    }

    override suspend fun existsById(bzValId: String): Boolean {
        return ccoBzValDataRepository.existsById(bzValId)
    }

    override fun findByCateCd(cateCd: String): Flow<BzVal> {
        return r2dbcEntityTemplate.select(BzVal::class.java)
            .matching(org.springframework.data.relational.core.query.Query.query(
                org.springframework.data.relational.core.query.Criteria.where("cate_cd").`is`(cateCd)
                    .and("use_yn").`is`(true)
            ))
            .all()
            .asFlow()
    }

    override suspend fun deleteById(bzValId: String, updater: String): Boolean {
        val entity = findById(bzValId) ?: return false
        entity.delete(updater)
        save(entity)
        return true
    }

    override suspend fun count(searchParam: BzValSearchParam): Long {
        var conditions = CCO_BZ_VAL.USE_YN.eq(DSL.param("useYn", searchParam.useYn ?: true))

        searchParam.cateCd?.let { cateCd ->
            conditions = conditions.and(CCO_BZ_VAL.CATE_CD.eq(DSL.param("cateCd", cateCd)))
        }

        searchParam.keyword?.let { keyword ->
            val searchCondition = when (searchParam.searchType) {
                BzValSearchParam.SearchType.BZ_VAL_ID ->
                    CCO_BZ_VAL.BZ_VAL_ID.like(DSL.param("bzValIdKeyword", "%$keyword%"))
                BzValSearchParam.SearchType.ITEM_VAL ->
                    CCO_BZ_VAL.ITEM_VAL01.like(DSL.param("itemVal01Keyword", "%$keyword%"))
                        .or(CCO_BZ_VAL.ITEM_VAL02.like(DSL.param("itemVal02Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL03.like(DSL.param("itemVal03Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL04.like(DSL.param("itemVal04Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL05.like(DSL.param("itemVal05Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL06.like(DSL.param("itemVal06Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL07.like(DSL.param("itemVal07Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL08.like(DSL.param("itemVal08Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL09.like(DSL.param("itemVal09Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL10.like(DSL.param("itemVal10Keyword", "%$keyword%")))
                BzValSearchParam.SearchType.CATE_CD ->
                    CCO_BZ_VAL.CATE_CD.like(DSL.param("cateCdKeyword", "%$keyword%"))
                BzValSearchParam.SearchType.ALL ->
                    CCO_BZ_VAL.BZ_VAL_ID.like(DSL.param("allBzValIdKeyword", "%$keyword%"))
                        .or(CCO_BZ_VAL.CATE_CD.like(DSL.param("allCateCdKeyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL01.like(DSL.param("allItemVal01Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL02.like(DSL.param("allItemVal02Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL03.like(DSL.param("allItemVal03Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL04.like(DSL.param("allItemVal04Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL05.like(DSL.param("allItemVal05Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL06.like(DSL.param("allItemVal06Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL07.like(DSL.param("allItemVal07Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL08.like(DSL.param("allItemVal08Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL09.like(DSL.param("allItemVal09Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL10.like(DSL.param("allItemVal10Keyword", "%$keyword%")))
            }
            conditions = conditions.and(searchCondition)
        }

        val query = dslContext
            .selectCount()
            .from(CCO_BZ_VAL)
            .where(conditions)

        var bindQuery = databaseClient.sql(query.sql)
            .bind("useYn", searchParam.useYn ?: true)

        searchParam.cateCd?.let { cateCd ->
            bindQuery = bindQuery.bind("cateCd", cateCd)
        }

        searchParam.keyword?.let { keyword ->
            when (searchParam.searchType) {
                BzValSearchParam.SearchType.BZ_VAL_ID ->
                    bindQuery = bindQuery.bind("bzValIdKeyword", "%$keyword%")
                BzValSearchParam.SearchType.ITEM_VAL -> {
                    bindQuery = bindQuery
                        .bind("itemVal01Keyword", "%$keyword%")
                        .bind("itemVal02Keyword", "%$keyword%")
                        .bind("itemVal03Keyword", "%$keyword%")
                        .bind("itemVal04Keyword", "%$keyword%")
                        .bind("itemVal05Keyword", "%$keyword%")
                        .bind("itemVal06Keyword", "%$keyword%")
                        .bind("itemVal07Keyword", "%$keyword%")
                        .bind("itemVal08Keyword", "%$keyword%")
                        .bind("itemVal09Keyword", "%$keyword%")
                        .bind("itemVal10Keyword", "%$keyword%")
                }
                BzValSearchParam.SearchType.CATE_CD ->
                    bindQuery = bindQuery.bind("cateCdKeyword", "%$keyword%")
                BzValSearchParam.SearchType.ALL -> {
                    bindQuery = bindQuery
                        .bind("allBzValIdKeyword", "%$keyword%")
                        .bind("allCateCdKeyword", "%$keyword%")
                        .bind("allItemVal01Keyword", "%$keyword%")
                        .bind("allItemVal02Keyword", "%$keyword%")
                        .bind("allItemVal03Keyword", "%$keyword%")
                        .bind("allItemVal04Keyword", "%$keyword%")
                        .bind("allItemVal05Keyword", "%$keyword%")
                        .bind("allItemVal06Keyword", "%$keyword%")
                        .bind("allItemVal07Keyword", "%$keyword%")
                        .bind("allItemVal08Keyword", "%$keyword%")
                        .bind("allItemVal09Keyword", "%$keyword%")
                        .bind("allItemVal10Keyword", "%$keyword%")
                }
            }
        }

        return bindQuery
            .fetch()
            .one()
            .map { row -> row["count"] as Long }
            .awaitSingle()
    }

    override fun findAll(searchParam: BzValSearchParam, pageable: Pageable): Flow<BzValResponse> {
        var conditions = CCO_BZ_VAL.USE_YN.eq(DSL.param("useYn", searchParam.useYn ?: true))

        searchParam.cateCd?.let { cateCd ->
            conditions = conditions.and(CCO_BZ_VAL.CATE_CD.eq(DSL.param("cateCd", cateCd)))
        }

        searchParam.keyword?.let { keyword ->
            val searchCondition = when (searchParam.searchType) {
                BzValSearchParam.SearchType.BZ_VAL_ID ->
                    CCO_BZ_VAL.BZ_VAL_ID.like(DSL.param("bzValIdKeyword", "%$keyword%"))
                BzValSearchParam.SearchType.ITEM_VAL ->
                    CCO_BZ_VAL.ITEM_VAL01.like(DSL.param("itemVal01Keyword", "%$keyword%"))
                        .or(CCO_BZ_VAL.ITEM_VAL02.like(DSL.param("itemVal02Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL03.like(DSL.param("itemVal03Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL04.like(DSL.param("itemVal04Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL05.like(DSL.param("itemVal05Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL06.like(DSL.param("itemVal06Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL07.like(DSL.param("itemVal07Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL08.like(DSL.param("itemVal08Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL09.like(DSL.param("itemVal09Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL10.like(DSL.param("itemVal10Keyword", "%$keyword%")))
                BzValSearchParam.SearchType.CATE_CD ->
                    CCO_BZ_VAL.CATE_CD.like(DSL.param("cateCdKeyword", "%$keyword%"))
                BzValSearchParam.SearchType.ALL ->
                    CCO_BZ_VAL.BZ_VAL_ID.like(DSL.param("allBzValIdKeyword", "%$keyword%"))
                        .or(CCO_BZ_VAL.CATE_CD.like(DSL.param("allCateCdKeyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL01.like(DSL.param("allItemVal01Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL02.like(DSL.param("allItemVal02Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL03.like(DSL.param("allItemVal03Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL04.like(DSL.param("allItemVal04Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL05.like(DSL.param("allItemVal05Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL06.like(DSL.param("allItemVal06Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL07.like(DSL.param("allItemVal07Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL08.like(DSL.param("allItemVal08Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL09.like(DSL.param("allItemVal09Keyword", "%$keyword%")))
                        .or(CCO_BZ_VAL.ITEM_VAL10.like(DSL.param("allItemVal10Keyword", "%$keyword%")))
            }
            conditions = conditions.and(searchCondition)
        }

        val query = dslContext
            .select(
                CCO_BZ_VAL.BZ_VAL_ID,
                CCO_BZ_VAL.CATE_CD,
                CCO_BZ_VAL.ITEM_VAL01,
                CCO_BZ_VAL.ITEM_VAL02,
                CCO_BZ_VAL.ITEM_VAL03,
                CCO_BZ_VAL.ITEM_VAL04,
                CCO_BZ_VAL.ITEM_VAL05,
                CCO_BZ_VAL.ITEM_VAL06,
                CCO_BZ_VAL.ITEM_VAL07,
                CCO_BZ_VAL.ITEM_VAL08,
                CCO_BZ_VAL.ITEM_VAL09,
                CCO_BZ_VAL.ITEM_VAL10,
                CCO_BZ_VAL.USE_YN,
                CCO_BZ_VAL.CREATOR,
                CCO_BZ_VAL.CREATE_DTIME,
                CCO_BZ_VAL.UPDATER,
                CCO_BZ_VAL.UPDATE_DTIME
            )
            .from(CCO_BZ_VAL)
            .where(conditions)
            .orderBy(CCO_BZ_VAL.BZ_VAL_ID.asc())
            .limit(DSL.param("pageSize", pageable.pageSize))
            .offset(DSL.param("pageOffset", pageable.offset.toInt()))

        var bindQuery = databaseClient.sql(query.sql)
            .bind("useYn", searchParam.useYn ?: true)

        searchParam.cateCd?.let { cateCd ->
            bindQuery = bindQuery.bind("cateCd", cateCd)
        }

        searchParam.keyword?.let { keyword ->
            when (searchParam.searchType) {
                BzValSearchParam.SearchType.BZ_VAL_ID ->
                    bindQuery = bindQuery.bind("bzValIdKeyword", "%$keyword%")
                BzValSearchParam.SearchType.ITEM_VAL -> {
                    bindQuery = bindQuery
                        .bind("itemVal01Keyword", "%$keyword%")
                        .bind("itemVal02Keyword", "%$keyword%")
                        .bind("itemVal03Keyword", "%$keyword%")
                        .bind("itemVal04Keyword", "%$keyword%")
                        .bind("itemVal05Keyword", "%$keyword%")
                        .bind("itemVal06Keyword", "%$keyword%")
                        .bind("itemVal07Keyword", "%$keyword%")
                        .bind("itemVal08Keyword", "%$keyword%")
                        .bind("itemVal09Keyword", "%$keyword%")
                        .bind("itemVal10Keyword", "%$keyword%")
                }
                BzValSearchParam.SearchType.CATE_CD ->
                    bindQuery = bindQuery.bind("cateCdKeyword", "%$keyword%")
                BzValSearchParam.SearchType.ALL -> {
                    bindQuery = bindQuery
                        .bind("allBzValIdKeyword", "%$keyword%")
                        .bind("allCateCdKeyword", "%$keyword%")
                        .bind("allItemVal01Keyword", "%$keyword%")
                        .bind("allItemVal02Keyword", "%$keyword%")
                        .bind("allItemVal03Keyword", "%$keyword%")
                        .bind("allItemVal04Keyword", "%$keyword%")
                        .bind("allItemVal05Keyword", "%$keyword%")
                        .bind("allItemVal06Keyword", "%$keyword%")
                        .bind("allItemVal07Keyword", "%$keyword%")
                        .bind("allItemVal08Keyword", "%$keyword%")
                        .bind("allItemVal09Keyword", "%$keyword%")
                        .bind("allItemVal10Keyword", "%$keyword%")
                }
            }
        }

        return bindQuery
            .bind("pageSize", pageable.pageSize)
            .bind("pageOffset", pageable.offset.toInt())
            .fetch()
            .all()
            .map { row ->
                BzValResponse(
                    bzValId = row["bz_val_id"] as String,
                    cateCd = row["cate_cd"] as String,
                    itemVal01 = row["item_val01"] as String?,
                    itemVal02 = row["item_val02"] as String?,
                    itemVal03 = row["item_val03"] as String?,
                    itemVal04 = row["item_val04"] as String?,
                    itemVal05 = row["item_val05"] as String?,
                    itemVal06 = row["item_val06"] as String?,
                    itemVal07 = row["item_val07"] as String?,
                    itemVal08 = row["item_val08"] as String?,
                    itemVal09 = row["item_val09"] as String?,
                    itemVal10 = row["item_val10"] as String?,
                    useYn = row["use_yn"] as Boolean,
                    creator = row["creator"] as String,
                    createDtime = row["create_dtime"] as LocalDateTime,
                    updater = row["updater"] as String,
                    updateDtime = row["update_dtime"] as LocalDateTime
                )
            }
            .asFlow()
    }
}
