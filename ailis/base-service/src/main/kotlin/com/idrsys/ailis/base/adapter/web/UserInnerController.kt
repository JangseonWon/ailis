package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.response.UserResponse
import com.idrsys.ailis.base.application.usecase.UserUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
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
}
