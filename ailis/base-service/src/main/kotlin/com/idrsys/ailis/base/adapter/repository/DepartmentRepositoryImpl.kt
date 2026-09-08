package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.adapter.persistence.mapper.toDepartment
import com.idrsys.ailis.base.adapter.persistence.mapper.toDepartmentWithDeptTypes
import com.idrsys.ailis.base.application.dto.query.DepartmentQuery
import com.idrsys.ailis.base.application.dto.request.department.DepartmentAutoSearchParam
import com.idrsys.ailis.base.application.dto.request.department.DepartmentSearchParam
import com.idrsys.ailis.base.application.dto.request.department.DepartmentSimpleSearchParam
import com.idrsys.ailis.base.application.dto.response.DeptAutoCompleteResponse
import com.idrsys.ailis.base.application.required.repository.DepartmentCustomRepository
import com.idrsys.ailis.base.domain.model.Department
import com.idrsys.ailis.base.generated.jooq.tables.CcoDept.CCO_DEPT
import com.idrsys.ailis.base.generated.jooq.tables.CcoDeptType.CCO_DEPT_TYPE
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitFirstOrNull
import org.jooq.Condition
import org.jooq.DSLContext
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
interface DepartmentDataRepository : CoroutineCrudRepository<Department, String>

@Repository
class DepartmentRepositoryImpl(
    private val departmentDataRepository: DepartmentDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : DepartmentCustomRepository {

    override fun findAll(): Flow<Department> {
        val query = dslContext
            .select(*CCO_DEPT.fields())
            .from(CCO_DEPT)
            .where(CCO_DEPT.USE_YN.isTrue)

        return databaseClient.sql(query.sql)
            .map { row, _ -> row.toDepartment() }
            .all()
            .asFlow()
    }

    override suspend fun save(department: Department): Department {
        return departmentDataRepository.save(department)
    }

    override suspend fun findById(deptCd: String): Department? {
        return departmentDataRepository.findById(deptCd)
    }

    override suspend fun existsById(deptCd: String): Boolean {
        return departmentDataRepository.existsById(deptCd)
    }

    override fun findAllByIdIn(deptCds: List<String>): Flow<Department> {
        if (deptCds.isEmpty()) {
            return emptyFlow()
        }
        val query = dslContext.selectFrom(CCO_DEPT)
            .where(CCO_DEPT.DEPT_CD.`in`(deptCds))

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        return statement
            .map { row, _ -> row.toDepartment() }
            .all()
            .asFlow()
    }

    override fun findForTree(): Flow<Department> {
        val query = dslContext.selectFrom(CCO_DEPT)
            .where(CCO_DEPT.USE_YN.isTrue)
            .orderBy(CCO_DEPT.DEPT_LVL.asc(), CCO_DEPT.SORT_ORDER.asc())

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        return statement
            .map { row, _ -> row.toDepartment() }
            .all()
            .asFlow()
    }

    override fun findBy(param: DepartmentSearchParam): Flow<Department> {
        val deptConditions = mutableListOf<Condition>(CCO_DEPT.USE_YN.isTrue)

        param.deptCd?.takeIf { it.isNotBlank() }?.let {
            deptConditions.add(CCO_DEPT.DEPT_CD.likeIgnoreCase("%${it.trim()}%"))
        }
        param.deptNm?.takeIf { it.isNotBlank() }?.let {
            deptConditions.add(CCO_DEPT.DEPT_NM.likeIgnoreCase("%${it.trim()}%"))
        }

        param.upDeptCd?.takeIf { it.isNotBlank() }?.let {
            deptConditions.add(CCO_DEPT.UP_DEPT_CD.eq(it))
        }

        val baseQuery = dslContext
            .selectDistinct(*CCO_DEPT.fields())
            .from(CCO_DEPT)

        val finalQuery = if (param.deptTypeCd?.isNotBlank() == true) {
            baseQuery
                .innerJoin(CCO_DEPT_TYPE)
                .on(CCO_DEPT_TYPE.DEPT_CD.eq(CCO_DEPT.DEPT_CD))
                .where(deptConditions)
                .and(CCO_DEPT_TYPE.DEPT_TYPE_CD.eq(param.deptTypeCd))
                .and(CCO_DEPT_TYPE.USE_YN.isTrue)
        } else {
            baseQuery.where(deptConditions)
        }

        val orderedQuery = finalQuery.orderBy(CCO_DEPT.DEPT_NM.asc(), CCO_DEPT.DEPT_LVL.asc(), CCO_DEPT.SORT_ORDER.asc())

        var statement = databaseClient.sql(orderedQuery.sql)
        orderedQuery.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        return statement
            .map { row, _ -> row.toDepartment() }
            .all()
            .asFlow()
    }

    override fun findByDeptTypeCd(deptTypeCd: String): Flow<Department> {
        val query = dslContext
            .selectDistinct(*CCO_DEPT.fields())
            .from(CCO_DEPT)
            .innerJoin(CCO_DEPT_TYPE)
            .on(CCO_DEPT_TYPE.DEPT_CD.eq(CCO_DEPT.DEPT_CD))
            .where(CCO_DEPT.USE_YN.isTrue)
            .and(CCO_DEPT_TYPE.DEPT_TYPE_CD.eq(deptTypeCd))
            .and(CCO_DEPT_TYPE.USE_YN.isTrue)
            .orderBy(CCO_DEPT.DEPT_LVL.asc(), CCO_DEPT.SORT_ORDER.asc())

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        return statement
            .map { row, _ -> row.toDepartment() }
            .all()
            .asFlow()
    }

    override fun findBy(param: DepartmentSimpleSearchParam): Flow<Department> {
        val deptConditions = mutableListOf<Condition>(CCO_DEPT.USE_YN.isTrue)

        param.deptCd?.takeIf { it.isNotBlank() }?.let {
            deptConditions.add(CCO_DEPT.DEPT_CD.likeIgnoreCase("%${it.trim()}%"))
        }
        param.deptNm?.takeIf { it.isNotBlank() }?.let {
            deptConditions.add(CCO_DEPT.DEPT_NM.likeIgnoreCase("%${it.trim()}%"))
        }

        if (param.deptLvls.isNotEmpty()) {
            deptConditions.add(CCO_DEPT.DEPT_LVL.`in`(param.deptLvls))
        }

        param.upDeptCd?.takeIf { it.isNotBlank() }?.let {
            deptConditions.add(CCO_DEPT.UP_DEPT_CD.eq(it))
        }

        // Build query with conditional JOIN for dept type filtering
        val baseQuery = dslContext
            .selectDistinct(*CCO_DEPT.fields())
            .from(CCO_DEPT)

        // ALL dept type filtering uses JOIN (including DT_TS)
        val finalQuery = if (param.deptTypeCd?.isNotBlank() == true) {
            baseQuery
                .innerJoin(CCO_DEPT_TYPE)
                .on(CCO_DEPT_TYPE.DEPT_CD.eq(CCO_DEPT.DEPT_CD))
                .where(deptConditions)
                .and(CCO_DEPT_TYPE.DEPT_TYPE_CD.eq(param.deptTypeCd))
                .and(CCO_DEPT_TYPE.USE_YN.isTrue)
        } else {
            baseQuery.where(deptConditions)
        }

        val orderedQuery = finalQuery.orderBy(CCO_DEPT.DEPT_LVL.asc(), CCO_DEPT.SORT_ORDER.asc())

        var statement = databaseClient.sql(orderedQuery.sql)
        orderedQuery.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        return statement
            .map { row, _ -> row.toDepartment() }
            .all()
            .asFlow()
    }

    override suspend fun findByKeywordForAutoComplete(param: DepartmentAutoSearchParam): List<DeptAutoCompleteResponse> {
        // Base conditions for CCO_DEPT
        val deptConditions = mutableListOf<Condition>(CCO_DEPT.USE_YN.isTrue)

        param.deptCd?.takeIf { it.isNotBlank() }?.let {
            deptConditions.add(CCO_DEPT.DEPT_CD.likeIgnoreCase("%${it.trim()}%"))
        }
        param.deptNm?.takeIf { it.isNotBlank() }?.let {
            deptConditions.add(CCO_DEPT.DEPT_NM.likeIgnoreCase("%${it.trim()}%"))
        }

        if (param.deptLvls.isNotEmpty()) {
            deptConditions.add(CCO_DEPT.DEPT_LVL.`in`(param.deptLvls))
        }

        param.upDeptCd?.takeIf { it.isNotBlank() }?.let {
            deptConditions.add(CCO_DEPT.UP_DEPT_CD.eq(it))
        }

        // Keyword filter (mandatory)
        param.keyword?.takeIf { it.isNotBlank() }?.let {
            deptConditions.add(
                CCO_DEPT.DEPT_CD.likeIgnoreCase("%$it%")
                    .or(CCO_DEPT.DEPT_NM.likeIgnoreCase("%$it%"))
            )
        } ?: return emptyList()

        // Build query with conditional JOIN for dept type filtering
        val baseQuery = dslContext
            .selectDistinct(CCO_DEPT.DEPT_CD, CCO_DEPT.DEPT_NM)
            .from(CCO_DEPT)

        // ALL dept type filtering uses JOIN (including DT_TS)
        val finalQuery = if (param.deptTypeCd?.isNotBlank() == true) {
            baseQuery
                .innerJoin(CCO_DEPT_TYPE)
                .on(CCO_DEPT_TYPE.DEPT_CD.eq(CCO_DEPT.DEPT_CD))
                .where(deptConditions)
                .and(CCO_DEPT_TYPE.DEPT_TYPE_CD.eq(param.deptTypeCd))
                .and(CCO_DEPT_TYPE.USE_YN.isTrue)
        } else {
            // No type filter
            baseQuery.where(deptConditions)
        }

        val orderedQuery = finalQuery.orderBy(CCO_DEPT.DEPT_CD.asc())

        var statement = databaseClient.sql(orderedQuery.sql)
        orderedQuery.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        return statement
            .map { row, _ ->
                DeptAutoCompleteResponse(
                    deptCd = row.get("dept_cd", String::class.java) ?: "",
                    deptNm = row.get("dept_nm", String::class.java) ?: ""
                )
            }
            .all()
            .collectList()
            .awaitFirstOrNull() ?: emptyList()
    }

    override suspend fun findByIdWithDeptTypes(deptCd: String): DepartmentQuery? {
        // 1. Department 기본 정보 조회
        val deptQuery = dslContext
            .selectFrom(CCO_DEPT)
            .where(CCO_DEPT.DEPT_CD.eq(deptCd))

        var deptStatement = databaseClient.sql(deptQuery.sql)
        deptQuery.bindValues.forEachIndexed { index, value ->
            deptStatement = deptStatement.bind(index, value!!)
        }

        val department = deptStatement
            .map { row, _ -> row.toDepartment() }
            .one()
            .awaitFirstOrNull() ?: return null

        // 2. DeptType 코드 리스트 조회
        val deptTypesQuery = dslContext
            .select(CCO_DEPT_TYPE.DEPT_TYPE_CD)
            .from(CCO_DEPT_TYPE)
            .where(CCO_DEPT_TYPE.DEPT_CD.eq(deptCd))
            .and(CCO_DEPT_TYPE.USE_YN.isTrue)
            .orderBy(CCO_DEPT_TYPE.DEPT_TYPE_CD.asc())

        var deptTypesStatement = databaseClient.sql(deptTypesQuery.sql)
        deptTypesQuery.bindValues.forEachIndexed { index, value ->
            deptTypesStatement = deptTypesStatement.bind(index, value!!)
        }

        val deptTypeCodes = deptTypesStatement
            .map { row, _ -> row.get("dept_type_cd", String::class.java) ?: "" }
            .all()
            .collectList()
            .awaitFirstOrNull() ?: emptyList()

        // 3. Department + DeptTypes 조합
        return department.toDepartmentWithDeptTypes(deptTypeCodes)
    }

    override suspend fun findDeptTypesByDeptCds(deptCds: List<String>): Map<String, List<String>> {
        if (deptCds.isEmpty()) {
            return emptyMap()
        }

        // Query all dept types for given department codes in single batch
        val query = dslContext
            .select(CCO_DEPT_TYPE.DEPT_CD, CCO_DEPT_TYPE.DEPT_TYPE_CD)
            .from(CCO_DEPT_TYPE)
            .where(CCO_DEPT_TYPE.DEPT_CD.`in`(deptCds))
            .and(CCO_DEPT_TYPE.USE_YN.isTrue)
            .orderBy(CCO_DEPT_TYPE.DEPT_CD.asc(), CCO_DEPT_TYPE.DEPT_TYPE_CD.asc())

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        // Fetch all results and group by deptCd
        val results = statement
            .map { row, _ ->
                val deptCd = row.get("dept_cd", String::class.java) ?: ""
                val deptTypeCd = row.get("dept_type_cd", String::class.java) ?: ""
                Pair(deptCd, deptTypeCd)
            }
            .all()
            .collectList()
            .awaitFirstOrNull() ?: emptyList()

        // Group by deptCd -> List<deptTypeCd>
        return results.groupBy({ it.first }, { it.second })
    }

    override suspend fun findDeptCdsByBranchBcd(branchBcd: String): List<String> {
        val query = dslContext.select(CCO_DEPT.DEPT_CD)
            .from(CCO_DEPT)
            .where(CCO_DEPT.BRANCH_BCD.eq(branchBcd))

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        return statement
            .map { row, _ -> row.get("dept_cd", String::class.java)!! }
            .all()
            .collectList()
            .awaitFirstOrNull() ?: emptyList()
    }

    override suspend fun findByBzoffiCd(bzoffiCd: String): DepartmentQuery? {
        val query = dslContext
            .selectFrom(CCO_DEPT)
            .where(CCO_DEPT.BZOFFI_CD.eq(bzoffiCd))
            .and(CCO_DEPT.BRANCH_BCD.notIn("100"))

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        val department = statement
            .map { row, _ -> row.toDepartment() }
            .one()
            .awaitFirstOrNull() ?: return null

        return department.toDepartmentWithDeptTypes(emptyList())
    }
}
