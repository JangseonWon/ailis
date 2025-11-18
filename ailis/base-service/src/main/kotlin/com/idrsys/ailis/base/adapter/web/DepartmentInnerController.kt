package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.response.DepartmentDetailResponse
import com.idrsys.ailis.base.application.dto.response.DepartmentResponse
import com.idrsys.ailis.base.application.usecase.DepartmentUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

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
}
