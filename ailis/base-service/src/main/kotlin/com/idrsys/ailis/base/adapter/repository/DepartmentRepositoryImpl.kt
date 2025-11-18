package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.adapter.persistence.mapper.toDepartment
import com.idrsys.ailis.base.application.dto.request.department.DepartmentSearchParam
import com.idrsys.ailis.base.application.required.repository.DepartmentCustomRepository
import com.idrsys.ailis.base.domain.model.Department
import com.idrsys.ailis.base.generated.jooq.tables.CcoDept.CCO_DEPT
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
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
            return kotlinx.coroutines.flow.emptyFlow()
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
        val conditions = mutableListOf<Condition>(CCO_DEPT.USE_YN.isTrue)
        param.deptCd?.takeIf { it.isNotBlank() }?.let { conditions.add(CCO_DEPT.DEPT_CD.likeIgnoreCase("%${it.trim()}%")) }
        param.deptNm?.takeIf { it.isNotBlank() }?.let { conditions.add(CCO_DEPT.DEPT_NM.likeIgnoreCase("%${it.trim()}%")) }
        param.deptTypeCd?.takeIf { it.isNotBlank() }?.let {
            conditions.add(CCO_DEPT.DEPT_TYPE_CD.eq(it))
            conditions.add(CCO_DEPT.DEPT_LVL.eq(4))
        }

        val query = dslContext.selectFrom(CCO_DEPT)
            .where(conditions)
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

    override fun findByDeptTypeCd(deptTypeCd: String): Flow<Department> {
        val query = dslContext.selectFrom(CCO_DEPT)
            .where(CCO_DEPT.DEPT_TYPE_CD.eq(deptTypeCd))
            .and(CCO_DEPT.USE_YN.isTrue)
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
}
