package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.request.department.DepartmentRegisterWrapper
import com.idrsys.ailis.base.application.dto.response.DepartmentDetailResponse
import com.idrsys.ailis.base.application.dto.response.DepartmentResponse
import com.idrsys.ailis.base.application.usecase.DepartmentUseCase
import com.idrsys.ailis.base.domain.model.Department
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import kotlinx.coroutines.flow.Flow
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/inner/departments")
@Tag(name = "DepartmentInnerController", description = "내부용 부서 Controller")
class DepartmentInnerController(
    private val departmentUseCase: DepartmentUseCase
) {

    @GetMapping
    @Operation(summary = "findAllDepartments", description = "내부용 부서 목록 리스트 조회")
    suspend fun findAllDepartments(): Flow<DepartmentResponse> {
        return departmentUseCase.findAll()
    }

    @PostMapping
    @Operation(summary = "registerDepartment", description = "부서 등록 및 수정")
    suspend fun registerDepartment(
        @Valid @RequestBody wrapper: DepartmentRegisterWrapper
    ): Department {
        return departmentUseCase.upsertDepartment(wrapper.command, wrapper.authId)
    }

    @GetMapping("/{departmentId}")
    @Operation(summary = "findDepartmentById", description = "내부용 부서 상세 조회")
    suspend fun findDepartmentById(
        @PathVariable departmentId: String
    ): DepartmentDetailResponse {
        return departmentUseCase.findDepartmentById(departmentId)
    }

    @GetMapping("/by-deptType")
    @Operation(summary = "findDepartmentByDeptTypeCd", description = "부서 타입별 하위 부서목록 조회")
    fun findDepartmentByDeptTypeCd(
        @RequestParam deptTypeCd: String
    ): Flow<DepartmentDetailResponse> {
        return departmentUseCase.findAllDepartmentsByDeptTypeCd(deptTypeCd)
    }

    @GetMapping("/byDeptCds")
    @Operation(summary = "getDepartmentsByDeptCds", description = "부서코드 목록으로 부서 조회")
    suspend fun getDepartmentsByDeptCds(
        @RequestParam deptCds: String
    ): List<DepartmentDetailResponse> {
        val deptCdsParam = deptCds.split(",").map { it.trim() }.filter { it.isNotBlank() }
        return departmentUseCase.findDepartmentsByDeptCds(deptCdsParam)
    }

    @GetMapping("/byBranchBcd")
    @Operation(summary = "getDeptCdsByBranchBcd", description = "영업소바코드코드로 부서코드 목록 조회")
    suspend fun getDeptCdsByBranchBcd(
        @RequestParam branchBcd: String
    ): List<String> {
        return departmentUseCase.getDeptCdsByBranchBcd(branchBcd)
    }

    @GetMapping("/byBzoffiCd")
    @Operation(summary = "findDepartmentByBzoffiCd", description = "영업소코드로 부서 조회")
    suspend fun findDepartmentByBzoffiCd(
        @RequestParam bzoffiCd: String
    ): DepartmentDetailResponse? {
        return departmentUseCase.findDepartmentByBzoffiCd(bzoffiCd)
    }
}
