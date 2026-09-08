package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.request.userlog.LoginLogCommand
import com.idrsys.ailis.base.application.dto.response.AdminInfoResponse
import com.idrsys.ailis.base.application.dto.response.UserDetailsResponse
import com.idrsys.ailis.base.application.usecase.AdminQueryUseCase
import com.idrsys.ailis.base.application.usecase.LoginLogUseCase
import com.idrsys.ailis.base.application.usecase.UserUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/inner/admin")
@Tag(name = "AdminInnerController", description = "관리자 내부 Controller")
class AdminInnerController(
    private val loginLogUseCase: LoginLogUseCase,
    private val adminQueryUseCase: AdminQueryUseCase,
    private val userUseCase: UserUseCase
) {

    @PostMapping("/login-succ")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "insertLoginLog", description = "관리자 로그인 로그 저장")
    suspend fun insertLoginLog(@RequestBody loginLog: LoginLogCommand) {
        loginLogUseCase.registerLoginLog(loginLog)
    }

    @PutMapping("/pwdwrong/{adminId}/increment")
    suspend fun incrementPwdWrongCount(@PathVariable adminId: String) {
        userUseCase.incrementLoginFailNum(adminId)
    }

    @GetMapping("/authinfo")
    @Operation(summary = "findByUsername", description = "사용자명으로 인증정보 조회")
    suspend fun findByUsername(@RequestParam username: String): UserDetailsResponse {
        return adminQueryUseCase.getAdminAuthInfo(username)
    }

    @GetMapping("/info")
    @Operation(summary = "getAdminInfo", description = "관리자 정보 조회")
    suspend fun getAdminInfo(@RequestParam adminId: String): AdminInfoResponse {
        return adminQueryUseCase.getAdminInfo(adminId)
    }
}
