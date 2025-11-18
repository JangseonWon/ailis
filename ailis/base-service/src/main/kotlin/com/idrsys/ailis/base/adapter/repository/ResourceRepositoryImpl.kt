package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.adapter.persistence.mapper.toResource
import com.idrsys.ailis.base.application.dto.request.resource.ResourceSearchParam
import com.idrsys.ailis.base.application.required.repository.ResourceCustomRepository
import com.idrsys.ailis.base.domain.model.Resource
import com.idrsys.ailis.base.generated.jooq.tables.CsyResource.CSY_RESOURCE
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitSingle
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.Query
import org.jooq.impl.DSL
import org.springframework.data.domain.Pageable
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface ResourceDataRepository : CoroutineCrudRepository<Resource, Long> {
    fun findByResourceTypeCd(resourceType: String): Flow<Resource>

    fun findByPathLike(path: String): Flow<Resource>
}

@Repository
class ResourceRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient,
    private val resourceDataRepository: ResourceDataRepository
) : ResourceCustomRepository {
    override suspend fun countResources(param: ResourceSearchParam): Long {
        val conditions = buildConditions(param)
        val query = dslContext.selectCount()
            .from(CSY_RESOURCE)
            .where(conditions)
        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, java.lang.Long::class.java)!!.toLong() }
            .one()
            .awaitSingle()
    }


    override suspend fun findResources(param: ResourceSearchParam, pageable: Pageable): Flow<Resource> {
        val conditions = buildConditions(param)

        val query = dslContext.selectFrom(CSY_RESOURCE)
            .where(conditions)
            .orderBy(CSY_RESOURCE.CREATE_DTIME)
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toResource() }
            .all()
            .asFlow()
    }

    override fun findResourceAuthoritiesWithConditions(resourceTypeCd: String): Flow<Resource> {
        val query = dslContext
            .select(
                CSY_RESOURCE.RESOURCE_ID,
                CSY_RESOURCE.RESOURCE_NM,
                CSY_RESOURCE.RESOURCE_TYPE_CD,
                CSY_RESOURCE.PATH,
                CSY_RESOURCE.DEPTH,
                CSY_RESOURCE.SELECTOR,
                CSY_RESOURCE.METHOD,
                CSY_RESOURCE.AUTH_CD,
                CSY_RESOURCE.USE_YN,
                CSY_RESOURCE.CREATOR,
                CSY_RESOURCE.CREATE_DTIME,
                CSY_RESOURCE.UPDATER,
                CSY_RESOURCE.UPDATE_DTIME
            )
            .from(CSY_RESOURCE)
            .where(
                CSY_RESOURCE.RESOURCE_TYPE_CD.eq(DSL.param("resourceTypeCd", resourceTypeCd))
                    .and(CSY_RESOURCE.USE_YN.eq(DSL.param("useYn", true)))
            )
            .orderBy(
                CSY_RESOURCE.DEPTH.desc(),
                CSY_RESOURCE.PATH.desc(),
                CSY_RESOURCE.METHOD.asc()
            )

        return databaseClient.sql(query.sql)
            .bind("resourceTypeCd", resourceTypeCd)
            .bind("useYn", true)
            .fetch()
            .all()
            .map { row ->
                Resource(
                    resourceId = row["resource_id"] as Long,
                    resourceNm = row["resource_nm"] as String,
                    resourceTypeCd = row["resource_type_cd"] as String,
                    path = row["path"] as  String,
                    depth = row["depth"] as Int,
                    selector = row["selector"] as String?,
                    method = row["method"] as String?,
                    authCd = row["auth_cd"] as String,
                    useYn = row["use_yn"] as Boolean,
                    creator = row["creator"] as String,
                    createDtime = row["create_dtime"] as LocalDateTime,
                    updater = row["updater"] as String,
                    updateDtime = row["update_dtime"] as LocalDateTime
                )
            }
            .asFlow()
    }

    override fun searchResources(param: ResourceSearchParam): Flow<Resource> {
        val conditions = buildConditions(param)

        val query = dslContext
            .select(*CSY_RESOURCE.fields())
            .from(CSY_RESOURCE)
            .where(conditions)
            .orderBy(
                CSY_RESOURCE.RESOURCE_NM.asc()
            )

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value -> statement = statement.bind(index, value) }

        return statement
            .map { row, _ -> row.toResource() }
            .all()
            .asFlow()
    }

    override suspend fun findById(resourceId: Long): Resource? = resourceDataRepository.findById(resourceId)

    override suspend fun existsById(resourceId: Long): Boolean = resourceDataRepository.existsById(resourceId)

    override fun findByResourceTypeCd(resourceTypeCd: String): Flow<Resource> = resourceDataRepository.findByResourceTypeCd(resourceTypeCd)

    override fun findByPathLike(path: String): Flow<Resource> = resourceDataRepository.findByPathLike(path)

    override suspend fun save(resource: Resource): Resource = resourceDataRepository.save(resource)

    private fun applyPaging(q: org.jooq.SelectLimitStep<out org.jooq.Record>, pageable: Pageable): Query {
        if(pageable.isUnpaged) return q
        else return q.limit(pageable.pageSize).offset(pageable.offset)
    }

    private fun buildConditions(searchParam: ResourceSearchParam): List<Condition> {
        val conds = mutableListOf<Condition>()

        conds += CSY_RESOURCE.USE_YN.eq(true)

        if (!searchParam.q.isNullOrBlank()) {
            val like = "%${searchParam.q.trim()}%"
            conds += CSY_RESOURCE.PATH.likeIgnoreCase(like)
                .or(CSY_RESOURCE.RESOURCE_NM.likeIgnoreCase(like))
                .or(CSY_RESOURCE.AUTH_CD.likeIgnoreCase(like))
        }

        searchParam.path?.takeIf { it.isNotBlank() }?.let { conds += CSY_RESOURCE.PATH.likeIgnoreCase("%$it%") }
        searchParam.resourceNm?.takeIf { it.isNotBlank() }?.let { conds += CSY_RESOURCE.RESOURCE_NM.likeIgnoreCase("%$it%") }
        searchParam.authCd?.takeIf { it.isNotBlank() }?.let { conds += CSY_RESOURCE.AUTH_CD.likeIgnoreCase("%$it%") }
        return conds
    }
}
