package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.request.userlog.LoginLogSearchParam
import com.idrsys.ailis.base.application.dto.response.LoginLogResponse
import com.idrsys.ailis.base.application.usecase.LoginLogUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api")
@Tag(name = "LoginLogController", description = "로그인 로그 Controller")
class LoginLogController(
    private val loginLogUseCase: LoginLogUseCase
) {

    @GetMapping("/login-logs/users")
    @Operation(summary = "searchLoginLogs", description = "접속로그 사용자별 목록 조회")
    suspend fun searchLoginLogs(
        @ParameterObject param: LoginLogSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<LoginLogResponse> {
        return loginLogUseCase.searchLoginLogs(param, pageable)
    }

    @GetMapping("/login-logs/users/{userId}")
    @Operation(summary = "searchLoginLogsByUserId", description = "접속로그 사용자별 목록 조회 (특정 사용자)")
    suspend fun searchLoginLogsByUserId(
        @PathVariable userId: String,
        @ParameterObject param: LoginLogSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<LoginLogResponse> {
        return loginLogUseCase.searchLoginLogsByUserId(userId, param, pageable)
    }
}
