package com.idrsys.ailis.fobase.adapter.repository

import com.idrsys.ailis.fobase.application.dto.request.system.SysCodeAutoCompleteParam
import com.idrsys.ailis.fobase.application.dto.request.system.SysCodeSearchParam
import com.idrsys.ailis.fobase.application.dto.response.SysCodeAutoCompleteResponse
import com.idrsys.ailis.fobase.application.required.repository.SysCodeCustomRepository
import com.idrsys.ailis.fobase.domain.model.SysCode
import com.idrsys.ailis.fobase.generated.jooq.Tables.CSY_SYSTEM_CODE
import kotlinx.coroutines.flow.Flow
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
interface SysCodeDataRepository : CoroutineCrudRepository<SysCode, String>

@Repository
class SysCodeRepositoryImpl(
    private val sysCodeRepository: SysCodeDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : SysCodeCustomRepository {
    override suspend fun save(sysCode: SysCode): SysCode {
        return sysCodeRepository.save(sysCode)
    }

    override suspend fun findById(sysCd: String): SysCode? {
        return sysCodeRepository.findById(sysCd)
    }

    override suspend fun existsById(sysCd: String): Boolean {
        return sysCodeRepository.existsById(sysCd)
    }

    override suspend fun findBySearchParam(param: SysCodeSearchParam, pageable: Pageable): Page<SysCode> {
        if (param.cateCd == "none") {
            return PageImpl(emptyList(), pageable, 0)
        }

        val condition = buildCondition(param)

        val totalElements = countSysCodeWhere(param)
        val query = dslContext.selectFrom(CSY_SYSTEM_CODE)
        .where(condition)
        .orderBy(CSY_SYSTEM_CODE.SORT_ORDER.asc())
        .limit(pageable.pageSize)
        .offset(pageable.offset.toInt())

        var statement = databaseClient.sql(query.sql)

        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value)
    }

    val content: List<SysCode> = statement.fetch()
        .all()
        .map { row -> toSysCode(row) }
        .asFlow()
        .toList()

    return PageImpl(content, pageable, totalElements)
    }

    override suspend fun findByCateCode(cateCd: String, pageable: Pageable): Page<SysCode> {
        val condition = CSY_SYSTEM_CODE.CATE_CD.eq(cateCd)

        val totalElements = countSysCodes()

        val query = dslContext.selectFrom(CSY_SYSTEM_CODE)
            .where(condition)
            .orderBy(CSY_SYSTEM_CODE.CD.asc())
            .limit(pageable.pageSize)
            .offset(pageable.offset.toInt())

        var statement = databaseClient.sql(query.sql)

        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value)
        }

        val content: List<SysCode> = statement.fetch()
            .all()
            .map { row -> toSysCode(row) }
            .asFlow()
            .toList()

        return PageImpl(content, pageable, totalElements)
    }

    private suspend fun countSysCodes(): Long {
        val countQuery = dslContext
            .selectCount()
            .from(CSY_SYSTEM_CODE)

        val bindQuery = databaseClient.sql(countQuery.sql)

        return bindQuery
            .fetch()
            .awaitSingle()
            .get("count").toString().toLong()
    }

    private suspend fun countSysCodeWhere(searchParam: SysCodeSearchParam): Long {
        val countQuery = dslContext
            .selectCount()
            .from(CSY_SYSTEM_CODE)
            .where(buildCondition(searchParam))

        var bindQuery = databaseClient.sql(countQuery.sql)
        searchParam.cd?.let { cd -> bindQuery = bindQuery.bind("cd", cd) }
        searchParam.cdNm?.let { cateNm -> bindQuery = bindQuery.bind("cateNm", "%$cateNm%") }
        searchParam.cateCd?.let { cateCd -> bindQuery = bindQuery.bind("cateCd", cateCd) }
        searchParam.useYn?.let { useYnValue -> bindQuery = bindQuery.bind("useYn", useYnValue) }

        return bindQuery
            .fetch()
            .awaitSingle()
            .get("count").toString().toLong()
    }

    private fun buildCondition(searchParam: SysCodeSearchParam): Condition {
        var conditions: Condition = DSL.trueCondition()

        searchParam.cd?.let { cd ->
            conditions = conditions.and(CSY_SYSTEM_CODE.CD.like(DSL.param("cd", cd)))
        }
        searchParam.cdNm?.let { cdNm ->
            conditions = conditions.and(CSY_SYSTEM_CODE.CD_NM.like(DSL.param("cdNm", "%$cdNm%")))
        }
        searchParam.cateCd?.let { cateCd ->
            conditions = conditions.and(CSY_SYSTEM_CODE.CATE_CD.eq(DSL.param("cateCd", cateCd)))
        }
        searchParam.useYn?.let { useYnValue ->
            conditions = conditions.and(CSY_SYSTEM_CODE.USE_YN.eq(DSL.param("useYn", useYnValue)))
        }

        return conditions
    }

    override suspend fun findByCateCds(cateCds: List<String>): List<SysCode> {
        if (cateCds.isEmpty()) return emptyList()

        val condition = CSY_SYSTEM_CODE.CATE_CD.`in`(cateCds)

        val query = dslContext.selectFrom(CSY_SYSTEM_CODE)
            .where(condition)
            .orderBy(CSY_SYSTEM_CODE.CATE_CD.asc(), CSY_SYSTEM_CODE.SORT_ORDER.asc())

        var statement = databaseClient.sql(query.sql)

        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value)
        }

        return statement.fetch()
            .all()
            .map { row -> toSysCode(row) }
            .asFlow()
            .toList()
    }

    override fun autoCompleteSysCodes(cateCd: String, param: SysCodeAutoCompleteParam): Flow<SysCodeAutoCompleteResponse> {
        var condition = CSY_SYSTEM_CODE.CATE_CD.eq(cateCd)
            .and(CSY_SYSTEM_CODE.USE_YN.eq(true))

        param.keyword?.takeIf { it.isNotBlank() }?.let { keyword ->
            val keywordPattern = "%$keyword%"
            condition = condition.and(
                CSY_SYSTEM_CODE.CD.likeIgnoreCase(keywordPattern)
                    .or(CSY_SYSTEM_CODE.CD_NM.likeIgnoreCase(keywordPattern))
            )
        }

        val query = dslContext.select(
            CSY_SYSTEM_CODE.CD,
            CSY_SYSTEM_CODE.CD_NM
        )
            .from(CSY_SYSTEM_CODE)
            .where(condition)
            .orderBy(CSY_SYSTEM_CODE.SORT_ORDER.asc())

        var statement = databaseClient.sql(query.sql)

        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value)
        }

        return statement.fetch()
            .all()
            .map { row ->
                SysCodeAutoCompleteResponse(
                    cd = row["cd"] as String,
                    cdNm = row["cd_nm"] as String
                )
            }
            .asFlow()
    }

    private fun toSysCode(row: Map<String, Any>): SysCode {
        return SysCode(
            cd = row["cd"] as String,
            cdNm = row["cd_nm"] as String,
            cdDesc = row["cd_desc"] as String?,
            cateCd = row["cate_cd"] as String?,
            depth = row["depth"] as Int,
            upCd = row["up_cd"] as String?,
            sortOrder = (row["sort_order"] as Int),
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