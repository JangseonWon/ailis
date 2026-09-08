package com.idrsys.ailis.fobase.adapter.repository

import com.idrsys.ailis.fobase.application.dto.request.category.CateCodeSearchParam
import com.idrsys.ailis.fobase.application.required.repository.CateCodeCustomRepository
import com.idrsys.ailis.fobase.domain.model.CateCode
import com.idrsys.ailis.fobase.generated.jooq.Tables.CSY_CATE_CODE
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.r2dbc.core.awaitSingle
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface CateCodeDataRepository : CoroutineCrudRepository<CateCode, String>

@Repository
class CateCodeRepositoryImpl(
    private val cateCodeRepository: CateCodeDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : CateCodeCustomRepository {
    override suspend fun save(cateCode: CateCode): CateCode {
        return cateCodeRepository.save(cateCode)
    }

    override suspend fun findById(cateCd: String): CateCode? {
        return cateCodeRepository.findById(cateCd)
    }

    override suspend fun existsById(cateCd: String): Boolean {
        return cateCodeRepository.existsById(cateCd)
    }

    override suspend fun findBySearchParam(param: CateCodeSearchParam, pageable: Pageable): Page<CateCode> {
        val condition = buildCondition(param)
        val totalElements = countCateCodes(param)
        val query = dslContext.selectFrom(CSY_CATE_CODE)
            .where(condition)
            .orderBy(CSY_CATE_CODE.CREATE_DTIME.desc())
            .limit(pageable.pageSize)
            .offset(pageable.offset.toInt())

        var statement = databaseClient.sql(query.sql)

        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value)
        }

        val content: List<CateCode> = statement.fetch()
            .all()
            .map { row -> toCateCode(row) }
            .asFlow()
            .toList()

        return PageImpl(content, pageable, totalElements)
    }

    private suspend fun countCateCodes(searchParam: CateCodeSearchParam): Long {
        val countQuery = dslContext
            .selectCount()
            .from(CSY_CATE_CODE)
            .where(buildCondition(searchParam))

        var bindQuery = databaseClient.sql(countQuery.sql)
        searchParam.cateNm?.let { cateNm -> bindQuery = bindQuery.bind("cateNm", "%$cateNm%") }
        searchParam.bizType?.let { bzDivCd -> bindQuery = bindQuery.bind("bzDivCd", "%$bzDivCd%") }
        searchParam.cateCd?.let { cateCd -> bindQuery = bindQuery.bind("cateCd", cateCd) }
        searchParam.useYn?.let { useYnValue -> bindQuery = bindQuery.bind("useYn", useYnValue) }

        return bindQuery
            .fetch()
            .awaitSingle()
            .get("count").toString().toLong()
    }

    private fun buildCondition(searchParam: CateCodeSearchParam): Condition {
        var conditions: Condition = DSL.trueCondition()

        searchParam.useYn?.let { useYn ->
            conditions = conditions.and(CSY_CATE_CODE.USE_YN.eq(DSL.param("useYn", useYn)))
        }

        searchParam.bizType?.let { bzDivCd ->
            conditions = conditions.and(CSY_CATE_CODE.BZ_DIV_CD.like(DSL.param("bzDivCd", "%$bzDivCd%")))
        }

        var orCondition: Condition = DSL.falseCondition()
        var hasOr = false

        searchParam.cateNm?.let { cateNm ->
            orCondition = orCondition.or(CSY_CATE_CODE.CATE_NM.like(DSL.param("cateNm", "%$cateNm%")))
            hasOr = true
        }

        searchParam.cateCd?.let { cateCd ->
            orCondition = orCondition.or(CSY_CATE_CODE.CATE_CD.equalIgnoreCase(DSL.param("cateCd", cateCd)))
            hasOr = true
        }

        if (hasOr) {
            conditions = conditions.and(orCondition)
        }

        return conditions
    }

    private fun toCateCode(row: Map<String, Any>): CateCode {
        return CateCode(
            cateCd = row["cate_cd"] as String,
            cateNm = row["cate_nm"] as String,
            cateCont = row["cate_cont"] as String?,
            bzDivCd = row["bz_div_cd"] as String?,
            sortOrder = (row["sort_order"] as Int?),
            etc1 = row["etc1"] as String?,
            etc2 = row["etc2"] as String?,
            etc3 = row["etc3"] as String?,
            remark = row["remark"] as String?,
            useYn = row["use_yn"] as Boolean,
            creator = row["creator"] as String,
            createDtime = row["create_dtime"] as LocalDateTime,
            updater = row["updater"] as String,
            updateDtime = row["update_dtime"] as LocalDateTime
        )
    }
}