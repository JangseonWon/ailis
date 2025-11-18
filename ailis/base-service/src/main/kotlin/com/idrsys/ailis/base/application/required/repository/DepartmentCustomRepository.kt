package com.idrsys.ailis.base.application.required.repository

import com.idrsys.ailis.base.application.dto.request.department.DepartmentSearchParam
import com.idrsys.ailis.base.domain.model.Department
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Sort

interface DepartmentCustomRepository {

    suspend fun save(department: Department): Department

    suspend fun findById(deptCd: String): Department?

    suspend fun existsById(deptCd: String): Boolean

    fun findAll(): Flow<Department>

    fun findAllByIdIn(deptCds: List<String>): Flow<Department>

    fun findForTree(): Flow<Department>

    fun findBy(param: DepartmentSearchParam): Flow<Department>

    fun findByDeptTypeCd(deptTypeCd: String): Flow<Department>
}
