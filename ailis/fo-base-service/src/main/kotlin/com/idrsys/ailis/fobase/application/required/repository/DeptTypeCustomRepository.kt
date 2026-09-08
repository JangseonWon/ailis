package com.idrsys.ailis.fobase.application.required.repository

import com.idrsys.ailis.fobase.domain.model.DeptType
import kotlinx.coroutines.flow.Flow

interface DeptTypeCustomRepository {

    suspend fun save(deptType: DeptType): DeptType

    suspend fun findById(deptTypeId: String): DeptType?

    suspend fun existsById(deptTypeId: String): Boolean

    suspend fun existsByDeptCdAndDeptTypeCd(deptCd: String, deptTypeCd: String): Boolean

    fun findAll(): Flow<DeptType>

    fun findByDeptCd(deptCd: String): Flow<DeptType>

    fun findByDeptCdIncludingDeleted(deptCd: String): Flow<DeptType>

    fun findByDeptTypeCd(deptTypeCd: String): Flow<DeptType>
}
