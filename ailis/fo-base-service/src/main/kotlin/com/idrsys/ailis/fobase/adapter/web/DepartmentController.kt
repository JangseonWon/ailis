package com.idrsys.ailis.fobase.adapter.web

import com.idrsys.ailis.fobase.application.dto.request.department.DepartmentSearchParam
import com.idrsys.ailis.fobase.application.dto.request.department.DepartmentUpdateCommand
import com.idrsys.ailis.fobase.application.dto.request.user.UserSearchParam
import com.idrsys.ailis.fobase.application.dto.response.DepartmentDetailResponse
import com.idrsys.ailis.fobase.shared.vo.AuthenticationAdmin
import com.idrsys.ailis.fobase.application.usecase.DepartmentUseCase
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Sort
import org.springframework.data.domain.Sort.Direction
import org.springframework.data.web.SortDefault
import org.springframework.web.bind.annotation.*
import com.idrsys.ailis.fobase.application.dto.request.department.DepartmentRegisterCommand
import com.idrsys.ailis.fobase.application.dto.request.department.DepartmentSimpleSearchParam
import com.idrsys.ailis.fobase.application.dto.response.DepartmentListResponse
import com.idrsys.ailis.fobase.application.dto.response.DepartmentListSimpleResponse
import com.idrsys.ailis.fobase.application.dto.response.DepartmentTreeResponse
import com.idrsys.ailis.fobase.application.dto.response.DeptAutoCompleteResponse
import com.idrsys.ailis.fobase.domain.model.Department
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.ResponseStatus

import com.idrsys.ailis.fobase.application.dto.response.UserResponse
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page

import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import jakarta.validation.Valid

@RestController
@RequestMapping("/api/departments")
@Tag(name = "DepartmentController", description = "부서 Controller" )
class DepartmentController(
    private val departmentUseCase: DepartmentUseCase,
) {

    @GetMapping
    @Operation(summary = "findAllDepartmentsAsTree", description = "부서 트리 목록 조회")
    suspend fun findAllDepartmentsAsTree(): List<DepartmentTreeResponse> {
        return departmentUseCase.findAllAsTree()
    }

    @GetMapping("/search")
    @Operation(summary = "searchDepartmentsAsList", description = "부서 목록 리스트 조회")
    suspend fun searchDepartmentsAsList(
        @ParameterObject param: DepartmentSearchParam,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): Flow<DepartmentListResponse> {
        return departmentUseCase.searchDepartments(param, auth)
    }

    @GetMapping("/{departmentId}")
    @Operation(summary = "findDepartmentById", description = "부서 상세 조회")
    suspend fun findDepartmentById(
        @PathVariable departmentId: String
    ): DepartmentDetailResponse {
        return departmentUseCase.findDepartmentById(departmentId)
    }

    @GetMapping("/{departmentId}/users")
    @Operation(summary = "findUsersByDepartmentId", description = "부서별 사용자 목록 조회")
    suspend fun findUsersByDepartmentId(
        @PathVariable departmentId: String,
        @ParameterObject param: UserSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<UserResponse> {
        return departmentUseCase.getUsersByDepartment(departmentId, param, pageable)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "registerDepartment", description = "부서 등록")
    suspend fun registerDepartment(
        @Valid @RequestBody command: DepartmentRegisterCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): Department {
        return departmentUseCase.registerDepartment(command, auth.adminId)
    }


    @PutMapping("/{departmentId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "updateDepartment", description = "부서 수정")
    suspend fun updateDepartment(
        @PathVariable departmentId: String,
        @Valid @RequestBody command: DepartmentUpdateCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): Department {
        return departmentUseCase.updateDepartment(departmentId, command, auth.adminId)
    }

    @DeleteMapping("/{departmentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "deleteDepartment", description = "부서 삭제")
    suspend fun deleteDepartment(
        @PathVariable departmentId: String,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ) {
        departmentUseCase.deleteDepartment(departmentId, auth.adminId)
    }

    @GetMapping("/simple-list")
    @Operation(summary = "getSimpleDepartments", description = "부서 목록 리스트 조회 (검색 조건 부서 select box 데이터 조회용)")
    suspend fun getSimpleDepartments(
        @ParameterObject param: DepartmentSimpleSearchParam
    ): Flow<DepartmentListSimpleResponse> {
        return departmentUseCase.getSimpleDepartments(param)
    }

    @GetMapping("/autocomplete")
    @Operation(summary = "getTestDepartmentAutoComplete", description = "검사 부서 자동완성 검색")
    suspend fun getTestDepartmentAutoComplete(
        @RequestParam keyword: String
    ): List<DeptAutoCompleteResponse> {
        return departmentUseCase.getTestDepartmentAutoComplete(keyword)
    }
}
