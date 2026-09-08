package com.idrsys.ailis.fobase.adapter.repository

import com.idrsys.ailis.fobase.adapter.persistence.mapper.toDepartmentOrNull
import com.idrsys.ailis.fobase.adapter.persistence.mapper.toUser
import com.idrsys.ailis.fobase.adapter.persistence.mapper.toUserAutoCompleteInfo
import com.idrsys.ailis.fobase.application.dto.query.UserAutoCompleteInfo
import com.idrsys.ailis.fobase.application.dto.request.user.UserAutoCompleteSearchParam
import com.idrsys.ailis.fobase.application.dto.request.user.UserSearchParam
import com.idrsys.ailis.fobase.application.required.repository.UserCustomRepository
import com.idrsys.ailis.fobase.domain.model.Department
import com.idrsys.ailis.fobase.domain.model.User
import com.idrsys.ailis.fobase.generated.jooq.Tables.CCO_DEPT
import com.idrsys.ailis.fobase.generated.jooq.tables.CcoUser.CCO_USER
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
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
                val dept = row.toDepartmentOrNull()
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
            .leftJoin(CCO_DEPT).on(CCO_USER.DEPT_CD.eq(CCO_DEPT.DEPT_CD))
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
            .orderBy(CCO_USER.USER_NM.asc())
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ ->
                val user = row.toUser()
                val dept = row.toDepartmentOrNull()
                user to dept
            }
            .all()
            .asFlow()
    }

    override fun findAllByIdIn(userIds: List<String>): Flow<User> {
        if (userIds.isEmpty()) {
            return emptyFlow()
        }

        val query = dslContext.selectFrom(CCO_USER)
            .where(CCO_USER.USER_ID.`in`(userIds))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v!!) }

        return sql
            .map { row, _ -> row.toUser() }
            .all()
            .asFlow()
    }

    override fun findAllWithDeptByIdIn(userIds: List<String>): Flow<Pair<User, Department?>> {
        if (userIds.isEmpty()) {
            return emptyFlow()
        }

        val query = dslContext
            .select(
                CCO_USER.asterisk(),
                CCO_DEPT.asterisk()
            )
            .from(CCO_USER)
            .leftJoin(CCO_DEPT).on(CCO_USER.DEPT_CD.eq(CCO_DEPT.DEPT_CD))
            .where(CCO_USER.USER_ID.`in`(userIds))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v!!) }

        return sql
            .map { row, _ ->
                val user = row.toUser()
                val dept = row.toDepartmentOrNull()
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
                .or(CCO_DEPT.DEPT_NM.likeIgnoreCase(like))
        }

        searchParam.userId?.takeIf { it.isNotBlank() }?.let { conds += CCO_USER.USER_ID.likeIgnoreCase("%$it%") }
        searchParam.userNm?.takeIf { it.isNotBlank() }?.let { conds += CCO_USER.USER_NM.likeIgnoreCase("%$it%") }
        searchParam.emailAddr?.takeIf { it.isNotBlank() }?.let { conds += CCO_USER.EMAIL_ADDR.likeIgnoreCase("%$it%") }
        searchParam.deptCd?.takeIf { it.isNotBlank() }?.let { conds += CCO_USER.DEPT_CD.likeIgnoreCase("%$it%") }
        searchParam.deptNm?.takeIf { it.isNotBlank() }?.let { conds += CCO_DEPT.DEPT_NM.likeIgnoreCase("%$it%") }
        searchParam.deptCds?.takeIf { it.isNotEmpty() }?.let { conds += CCO_USER.DEPT_CD.`in`(it) }
        searchParam.useYn?.let { conds += CCO_USER.USE_YN.eq(it) }
        return conds
    }

    override fun findUserAutoComplete(searchParam: UserAutoCompleteSearchParam): Flow<UserAutoCompleteInfo> {
        val keyword = searchParam.userIdNm?.takeIf { it.isNotBlank() }
            ?: return emptyFlow()

        val conditions = mutableListOf<Condition>()

        // 1. userId OR userNm LIKE 검색
        conditions += CCO_USER.USER_ID.containsIgnoreCase(keyword)
            .or(CCO_USER.USER_NM.containsIgnoreCase(keyword))

        // 2. useYn = true 필터
        conditions += CCO_USER.USE_YN.isTrue

        // 3. 쿼리 생성
        val query = dslContext.select(
            CCO_USER.USER_ID,
            CCO_USER.USER_NM
        )
            .from(CCO_USER)
            .where(conditions)
            .orderBy(CCO_USER.USER_ID.asc())
            .limit(50)  // 자동완성 결과 제한

        // 4. SQL 바인딩
        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        // 5. Flow 반환
        return sql
            .map { row, _ -> row.toUserAutoCompleteInfo() }
            .all()
            .asFlow()
    }
}
