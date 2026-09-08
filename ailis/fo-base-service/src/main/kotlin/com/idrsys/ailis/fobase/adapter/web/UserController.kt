package com.idrsys.ailis.fobase.adapter.web

import com.idrsys.ailis.fobase.application.dto.request.user.UserAutoCompleteSearchParam
import com.idrsys.ailis.fobase.application.dto.request.user.UserRegisterCommand
import com.idrsys.ailis.fobase.application.dto.request.user.UserSearchParam
import com.idrsys.ailis.fobase.application.dto.request.user.UserUpdateCommand
import com.idrsys.ailis.fobase.application.dto.response.UserAutoCompleteResponse
import com.idrsys.ailis.fobase.application.dto.response.UserResponse
import com.idrsys.ailis.fobase.application.usecase.UserUseCase
import com.idrsys.ailis.fobase.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/users")
@Tag(name = "UserController", description = "사용자 Controller")
class UserController(
    private val userUseCase: UserUseCase
) {
    @GetMapping("/{userId}")
    @Operation(summary = "user", description = "사용자 조회")
    suspend fun getUser(
        @PathVariable userId: String,
    ): UserResponse {
        return userUseCase.getUser(userId)
    }

    @GetMapping
    @Operation(summary = "userPage", description = "사용자 목록 조회")
    suspend fun getUserList(
        @ParameterObject @Parameter(hidden = true) searchParam: UserSearchParam,
        @PageableDefault(page = 0, size = 20) pageable: Pageable
    ): Page<UserResponse> {
        return userUseCase.getUserPage(searchParam, pageable)
    }

    @GetMapping("/search")
    @Operation(summary = "users", description = "사용자 목록 조회")
    suspend fun getUserList(
        @ParameterObject @Parameter(hidden = true) searchParam: UserSearchParam,
    ): Flow<UserResponse> {
        return userUseCase.getUsersWithDept(searchParam)
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "registerUser", description = "사용자 등록")
    suspend fun registerUser(
        @RequestBody command: UserRegisterCommand, @JwtAuthorization auth: AuthenticationAdmin
    ): UserResponse {
        return userUseCase.registerUser(command, auth.adminId)
    }

    @PutMapping("/{userId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "updateUser", description = "사용자 수정")
    suspend fun updateUser(
        @PathVariable userId: String,
        @RequestBody command: UserUpdateCommand,
        @JwtAuthorization auth: AuthenticationAdmin
    ): UserResponse {
        return userUseCase.updateUser(userId, command, auth.adminId)
    }
    @PostMapping("/{userId}/reset-password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "resetPassword", description = "사용자 비밀번호 초기화")
    suspend fun resetPassword(
        @PathVariable userId: String,
        @JwtAuthorization auth: AuthenticationAdmin
    ) {
        userUseCase.resetPassword(userId, auth.adminId)
    }

    @GetMapping("/autoComplete")
    @Operation(summary = "getUserAutoCompleteList", description = "사용자 자동완성 조회")
    fun getUserAutoCompleteList(
        @ParameterObject @Parameter(hidden = true) searchParam: UserAutoCompleteSearchParam
    ): Flow<UserAutoCompleteResponse> {
        return userUseCase.getUserAutoCompleteList(searchParam)
    }
}
