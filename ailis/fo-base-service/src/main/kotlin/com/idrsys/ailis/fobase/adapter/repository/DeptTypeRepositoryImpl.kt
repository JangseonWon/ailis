package com.idrsys.ailis.fobase.adapter.repository

import com.idrsys.ailis.fobase.adapter.persistence.mapper.toDeptType
import com.idrsys.ailis.fobase.application.required.repository.DeptTypeCustomRepository
import com.idrsys.ailis.fobase.domain.model.DeptType
import com.idrsys.ailis.fobase.generated.jooq.tables.CcoDeptType.CCO_DEPT_TYPE
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitFirstOrNull
import org.jooq.DSLContext
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
interface DeptTypeDataRepository : CoroutineCrudRepository<DeptType, String>

@Repository
class DeptTypeRepositoryImpl(
    private val deptTypeDataRepository: DeptTypeDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : DeptTypeCustomRepository {

    override suspend fun save(deptType: DeptType): DeptType {
        return deptTypeDataRepository.save(deptType)
    }

    override suspend fun findById(deptTypeId: String): DeptType? {
        return deptTypeDataRepository.findById(deptTypeId)
    }

    override suspend fun existsById(deptTypeId: String): Boolean {
        return deptTypeDataRepository.existsById(deptTypeId)
    }

    override suspend fun existsByDeptCdAndDeptTypeCd(deptCd: String, deptTypeCd: String): Boolean {
        val query = dslContext
            .selectCount()
            .from(CCO_DEPT_TYPE)
            .where(CCO_DEPT_TYPE.DEPT_CD.eq(deptCd))
            .and(CCO_DEPT_TYPE.DEPT_TYPE_CD.eq(deptTypeCd))

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        val count = statement
            .map { row, _ -> row.get(0, Long::class.java) ?: 0L }
            .first()
            .awaitFirstOrNull() ?: 0L

        return count > 0
    }

    override fun findAll(): Flow<DeptType> {
        val query = dslContext
            .selectFrom(CCO_DEPT_TYPE)
            .where(CCO_DEPT_TYPE.USE_YN.isTrue)
            .orderBy(CCO_DEPT_TYPE.DEPT_CD.asc(), CCO_DEPT_TYPE.DEPT_TYPE_CD.asc())

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        return statement
            .map { row, _ -> row.toDeptType() }
            .all()
            .asFlow()
    }

    override fun findByDeptCd(deptCd: String): Flow<DeptType> {
        val query = dslContext
            .selectFrom(CCO_DEPT_TYPE)
            .where(CCO_DEPT_TYPE.DEPT_CD.eq(deptCd))
            .and(CCO_DEPT_TYPE.USE_YN.isTrue)
            .orderBy(CCO_DEPT_TYPE.DEPT_TYPE_CD.asc())

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        return statement
            .map { row, _ -> row.toDeptType() }
            .all()
            .asFlow()
    }

    override fun findByDeptCdIncludingDeleted(deptCd: String): Flow<DeptType> {
        val query = dslContext
            .selectFrom(CCO_DEPT_TYPE)
            .where(CCO_DEPT_TYPE.DEPT_CD.eq(deptCd))
            .orderBy(CCO_DEPT_TYPE.DEPT_TYPE_CD.asc())

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        return statement
            .map { row, _ -> row.toDeptType() }
            .all()
            .asFlow()
    }

    override fun findByDeptTypeCd(deptTypeCd: String): Flow<DeptType> {
        val query = dslContext
            .selectFrom(CCO_DEPT_TYPE)
            .where(CCO_DEPT_TYPE.DEPT_TYPE_CD.eq(deptTypeCd))
            .and(CCO_DEPT_TYPE.USE_YN.isTrue)
            .orderBy(CCO_DEPT_TYPE.DEPT_CD.asc())

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        return statement
            .map { row, _ -> row.toDeptType() }
            .all()
            .asFlow()
    }
}
