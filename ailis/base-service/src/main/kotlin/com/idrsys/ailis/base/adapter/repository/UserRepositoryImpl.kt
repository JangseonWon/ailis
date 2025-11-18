package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.adapter.persistence.mapper.toDepartment
import com.idrsys.ailis.base.adapter.persistence.mapper.toUser
import com.idrsys.ailis.base.application.dto.request.user.UserSearchParam
import com.idrsys.ailis.base.domain.model.User
import com.idrsys.ailis.base.application.required.repository.UserCustomRepository
import com.idrsys.ailis.base.domain.model.Department
import com.idrsys.ailis.base.generated.jooq.Tables.CCO_DEPT
import com.idrsys.ailis.base.generated.jooq.tables.CcoUser.CCO_USER
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.Query
import org.springframework.data.domain.Pageable
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
interface UserDataRepository : CoroutineCrudRepository<User, String>

@Repository
class UserRepositoryImpl(
    private val userDataRepository: UserDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : UserCustomRepository {
    override fun findAll(): Flow<User> {
        return userDataRepository.findAll()
    }

    override suspend fun save(user: User): User {
        return userDataRepository.save(user)
    }

    override suspend fun findById(userId: String): User? {
        return userDataRepository.findById(userId)
    }

    override suspend fun findUserWithDeptById(userId: String): Pair<User, Department?>? {
        val query = dslContext
            .select(
                CCO_USER.asterisk(),
                CCO_DEPT.asterisk()
            )
            .from(CCO_USER)
            .leftJoin(CCO_DEPT).on(CCO_USER.DEPT_CD.eq(CCO_DEPT.DEPT_CD))
            .where(CCO_USER.USER_ID.eq(userId))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ ->
                val user = row.toUser()
                val deptCd = row.get(CCO_DEPT.DEPT_CD.name, CCO_DEPT.DEPT_CD.dataType.type)
                val dept = if (deptCd != null) row.toDepartment() else null
                user to dept
            }
            .one()
            .awaitSingleOrNull()

    }

    override suspend fun existsById(userId: String): Boolean {
        return userDataRepository.existsById(userId)
    }

    override suspend fun countUsers(searchParam: UserSearchParam): Long {
        val conditions = buildConditions(searchParam)
        val query = dslContext.selectCount()
            .from(CCO_USER)
            .where(conditions)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, java.lang.Long::class.java)!!.toLong() }
            .one()
            .awaitSingle()
    }

    override fun findUsers(searchParam: UserSearchParam, pageable: Pageable): Flow<User> {
        val conditions = buildConditions(searchParam)

        val query = dslContext.selectFrom(CCO_USER)
            .where(conditions)
            .orderBy(CCO_USER.USER_ID.asc())
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toUser() }
            .all()
            .asFlow()
    }

    override fun findUsersWithDept(searchParam: UserSearchParam, pageable: Pageable): Flow<Pair<User, Department?>> {
        val conditions = buildConditions(searchParam)

        val query = dslContext
            .select(
                CCO_USER.asterisk(),
                CCO_DEPT.asterisk()
            )
            .from(CCO_USER)
            .leftJoin(CCO_DEPT).on(CCO_USER.DEPT_CD.eq(CCO_DEPT.DEPT_CD))
            .where(conditions)
            .orderBy(CCO_USER.USER_ID.asc())
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ ->
                val user = row.toUser()
                val deptCd = row.get(CCO_DEPT.DEPT_CD.name, CCO_DEPT.DEPT_CD.dataType.type)
                val dept = if (deptCd != null) row.toDepartment() else null
                user to dept
            }
            .all()
            .asFlow()
    }

    private fun applyPaging(q: org.jooq.SelectLimitStep<out org.jooq.Record>, pageable: Pageable): Query {
        if(pageable.isUnpaged) return q
        else return q.limit(pageable.pageSize).offset(pageable.offset)
    }

    private fun buildConditions(searchParam: UserSearchParam): List<Condition> {
        val conds = mutableListOf<Condition>()

        if (!searchParam.q.isNullOrBlank()) {
            val like = "%${searchParam.q.trim()}%"
            conds += CCO_USER.USER_NM.likeIgnoreCase(like)
                .or(CCO_USER.EMAIL_ADDR.likeIgnoreCase(like))
                .or(CCO_USER.USER_ID.likeIgnoreCase(like))
                .or(CCO_USER.DEPT_CD.likeIgnoreCase(like))
        }

        searchParam.userId?.takeIf { it.isNotBlank() }?.let { conds += CCO_USER.USER_ID.likeIgnoreCase("%$it%") }
        searchParam.userNm?.takeIf { it.isNotBlank() }?.let { conds += CCO_USER.USER_NM.likeIgnoreCase("%$it%") }
        searchParam.emailAddr?.takeIf { it.isNotBlank() }?.let { conds += CCO_USER.EMAIL_ADDR.likeIgnoreCase("%$it%") }
        searchParam.deptCd?.takeIf { it.isNotBlank() }?.let { conds += CCO_USER.DEPT_CD.likeIgnoreCase("%$it%") }
        searchParam.deptCds?.takeIf { it.isNotEmpty() }?.let { conds += CCO_USER.DEPT_CD.`in`(it) }
        searchParam.useYn?.let { conds += CCO_USER.USE_YN.eq(it) }
        return conds
    }
}
