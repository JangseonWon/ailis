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
        val conditions = buildSearchConditions(searchParam)
        val query = dslContext
            .selectCount()
            .from(CCO_BZ_VAL)
            .where(conditions)

        val bindQuery = bindSearchParameters(
            databaseClient.sql(query.sql),
            searchParam
        )

        return bindQuery
            .fetch()
            .one()
            .map { row -> row["count"] as? Long ?: 0L }
            .awaitSingle()
    }

    private fun buildSearchConditions(searchParam: BzValSearchParam): org.jooq.Condition {
        var conditions = CCO_BZ_VAL.USE_YN.eq(DSL.param("useYn", true))

        searchParam.cateCd?.let { cateCd ->
            conditions = conditions.and(CCO_BZ_VAL.CATE_CD.eq(DSL.param("cateCd", cateCd)))
        }

        // 동적 필드 검색 (평탄화된 itemVal01~10)
        searchParam.getFieldValuesMap().forEach { (fieldName, value) ->
            val field = getFieldByName(fieldName)
            if (field != null) {
                conditions = conditions.and(field.like(DSL.param("search_$fieldName", "%$value%")))
            }
        }

        return conditions
    }

    private fun bindSearchParameters(
        initialQuery: DatabaseClient.GenericExecuteSpec,
        searchParam: BzValSearchParam
    ): DatabaseClient.GenericExecuteSpec {
        var bindQuery = initialQuery.bind("useYn", true)

        searchParam.cateCd?.let { cateCd ->
            bindQuery = bindQuery.bind("cateCd", cateCd)
        }

        // 동적 필드값 바인딩 (평탄화된 itemVal01~10)
        searchParam.getFieldValuesMap().forEach { (fieldName, value) ->
            bindQuery = bindQuery.bind("search_$fieldName", "%$value%")
        }

        return bindQuery
    }

    private fun getFieldByName(fieldName: String): org.jooq.Field<String>? {
        return when (fieldName.lowercase()) {
            "bzvalid" -> CCO_BZ_VAL.BZ_VAL_ID
            "catecd" -> CCO_BZ_VAL.CATE_CD
            "itemval01" -> CCO_BZ_VAL.ITEM_VAL01
            "itemval02" -> CCO_BZ_VAL.ITEM_VAL02
            "itemval03" -> CCO_BZ_VAL.ITEM_VAL03
            "itemval04" -> CCO_BZ_VAL.ITEM_VAL04
            "itemval05" -> CCO_BZ_VAL.ITEM_VAL05
            "itemval06" -> CCO_BZ_VAL.ITEM_VAL06
            "itemval07" -> CCO_BZ_VAL.ITEM_VAL07
            "itemval08" -> CCO_BZ_VAL.ITEM_VAL08
            "itemval09" -> CCO_BZ_VAL.ITEM_VAL09
            "itemval10" -> CCO_BZ_VAL.ITEM_VAL10
            else -> null
        }
    }

    override fun findAll(searchParam: BzValSearchParam, pageable: Pageable): Flow<BzValResponse> {
        val conditions = buildSearchConditions(searchParam)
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

        val bindQuery = bindSearchParameters(
            databaseClient.sql(query.sql),
            searchParam
        )

        return bindQuery
            .bind("pageSize", pageable.pageSize)
            .bind("pageOffset", pageable.offset.toInt())
            .fetch()
            .all()
            .map { row -> mapToBzValResponse(row) }
            .asFlow()
    }

    private fun mapToBzValResponse(row: Map<String, Any>): BzValResponse {
        return BzValResponse(
            bzValId = row["bz_val_id"] as? String
                ?: throw IllegalStateException("bz_val_id is required but was null"),
            cateCd = row["cate_cd"] as? String
                ?: throw IllegalStateException("cate_cd is required but was null"),
            itemVal01 = row["item_val01"] as? String,
            itemVal02 = row["item_val02"] as? String,
            itemVal03 = row["item_val03"] as? String,
            itemVal04 = row["item_val04"] as? String,
            itemVal05 = row["item_val05"] as? String,
            itemVal06 = row["item_val06"] as? String,
            itemVal07 = row["item_val07"] as? String,
            itemVal08 = row["item_val08"] as? String,
            itemVal09 = row["item_val09"] as? String,
            itemVal10 = row["item_val10"] as? String,
            useYn = row["use_yn"] as? Boolean ?: false,
            creator = row["creator"] as? String
                ?: throw IllegalStateException("creator is required but was null"),
            createDtime = row["create_dtime"] as? LocalDateTime
                ?: throw IllegalStateException("create_dtime is required but was null"),
            updater = row["updater"] as? String
                ?: throw IllegalStateException("updater is required but was null"),
            updateDtime = row["update_dtime"] as? LocalDateTime
                ?: throw IllegalStateException("update_dtime is required but was null")
        )
    }
}
