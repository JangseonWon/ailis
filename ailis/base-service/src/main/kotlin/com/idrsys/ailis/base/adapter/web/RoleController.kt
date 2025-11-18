package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.request.role.RoleRegisterCommand
import com.idrsys.ailis.base.application.dto.response.RoleResponse
import com.idrsys.ailis.base.application.usecase.RoleUseCase
import com.idrsys.ailis.base.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/roles")
@Tag(name = "RoleController", description = "권한 Controller")
class RoleController(
    private val roleUseCase: RoleUseCase
) {

    @GetMapping
    @Operation(summary = "roles", description = "역할별 권한 설정 조회")
    suspend fun getRoleList(): Flow<RoleResponse> {
        return roleUseCase.getRoles()
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "registerRole", description = "역할별 권한 설정 저장")
    suspend fun registerUser(
        @RequestBody command: RoleRegisterCommand, @JwtAuthorization auth: AuthenticationAdmin
    ): RoleResponse {
        return roleUseCase.registerRole(command, auth.adminId)
    }
}