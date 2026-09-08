package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.department.DepartmentSearchParam
import com.idrsys.ailis.base.application.dto.request.department.DepartmentRegisterCommand
import com.idrsys.ailis.base.application.dto.request.department.DepartmentSimpleSearchParam
import com.idrsys.ailis.base.application.dto.request.department.DepartmentUpdateCommand
import com.idrsys.ailis.base.application.dto.request.user.UserSearchParam
import com.idrsys.ailis.base.application.dto.response.*
import com.idrsys.ailis.base.application.dto.response.UserResponse
import com.idrsys.ailis.base.domain.model.Department
import com.idrsys.ailis.base.shared.vo.AuthenticationAdmin
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface DepartmentUseCase {
    suspend fun findAll(): Flow<DepartmentResponse>
    suspend fun findAllAsTree(): List<DepartmentTreeResponse>
    suspend fun searchDepartments(param: DepartmentSearchParam, auth: AuthenticationAdmin): Flow<DepartmentListResponse>
    suspend fun registerDepartment(command: DepartmentRegisterCommand, creator: String): Department
    suspend fun updateDepartment(departmentId: String, command: DepartmentUpdateCommand, updater: String): Department
    suspend fun upsertDepartment(command: DepartmentRegisterCommand, creator: String): Department
    suspend fun findDepartmentById(departmentId: String): DepartmentDetailResponse
    suspend fun deleteDepartment(departmentId: String, updater: String)
    suspend fun getUsersByDepartment(departmentId: String, param: UserSearchParam, pageable: Pageable): Page<UserResponse>
    fun findAllDepartmentsByDeptTypeCd(deptTypeCd: String): Flow<DepartmentDetailResponse>
    suspend fun getSimpleDepartments(param: DepartmentSimpleSearchParam): Flow<DepartmentListSimpleResponse>
    suspend fun getTestDepartmentAutoComplete(keyword: String): List<DeptAutoCompleteResponse>
    suspend fun findDepartmentsByDeptCds(deptCds: List<String>): List<DepartmentDetailResponse>
    suspend fun getDeptCdsByBranchBcd(branchBcd: String): List<String>
    suspend fun findDepartmentByBzoffiCd(bzoffiCd: String): DepartmentDetailResponse?
}
