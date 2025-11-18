package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.department.DepartmentSearchParam
import com.idrsys.ailis.base.application.dto.request.department.DepartmentRegisterCommand
import com.idrsys.ailis.base.application.dto.request.department.DepartmentUpdateCommand
import com.idrsys.ailis.base.application.dto.response.*
import com.idrsys.ailis.base.application.dto.response.UserResponse
import com.idrsys.ailis.base.domain.model.Department
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface DepartmentUseCase {
    suspend fun findAll(): Flow<DepartmentResponse>
    suspend fun findAllAsTree(): List<DepartmentTreeResponse>
    fun searchDepartments(param: DepartmentSearchParam): Flow<DepartmentListResponse>
    suspend fun registerDepartment(command: DepartmentRegisterCommand, creator: String): Department
    suspend fun updateDepartment(departmentId: String, command: DepartmentUpdateCommand, updater: String): Department
    suspend fun findDepartmentById(departmentId: String): DepartmentDetailResponse
    suspend fun deleteDepartment(departmentId: String, updater: String)
    suspend fun getUsersByDepartment(departmentId: String, pageable: Pageable): Page<UserResponse>
    fun findAllDepartmentsByDeptTypeCd(deptTypeCd: String): Flow<DepartmentDetailResponse>
}
