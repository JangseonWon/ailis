package com.idrsys.ailis.fobase.adapter.web

import com.idrsys.ailis.fobase.application.dto.request.user.UserAutoCompleteSearchParam
import com.idrsys.ailis.fobase.application.dto.response.UserAutoCompleteResponse
import com.idrsys.ailis.fobase.application.dto.response.UserResponse
import com.idrsys.ailis.fobase.application.usecase.UserUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springdoc.core.annotations.ParameterObject
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/inner/users")
@Tag(name = "UserInnerController", description = "내부용 사용자 Controller")
class UserInnerController(
    private val userUseCase: UserUseCase
) {

    @GetMapping
    @Operation(summary = "user", description = "내부용 사용자 목록 조회")
    suspend fun getUsers(): Flow<UserResponse> {
        return userUseCase.getUsers()
    }


    @GetMapping("/{userId}")
    @Operation(summary = "user", description = "내부용 사용자 조회")
    suspend fun getUser(
        @PathVariable userId: String,
    ): UserResponse {
        return userUseCase.getUser(userId)
    }

    @GetMapping("/byids")
    @Operation(summary = "users by ids", description = "내부용 사용자 ID 목록으로 조회")
    suspend fun getUsersByIds(
        @RequestParam ids: String
    ): List<UserResponse> {
        val userIds = ids.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        return userUseCase.getUsersByIds(userIds)
    }

    @GetMapping("/autoComplete")
    @Operation(summary = "getUserAutoCompleteList", description = "내부용 사용자 자동완성 조회")
    fun getUserAutoCompleteList(
        @ParameterObject @Parameter(hidden = true) searchParam: UserAutoCompleteSearchParam
    ): Flow<UserAutoCompleteResponse> {
        return userUseCase.getUserAutoCompleteList(searchParam)
    }
}
