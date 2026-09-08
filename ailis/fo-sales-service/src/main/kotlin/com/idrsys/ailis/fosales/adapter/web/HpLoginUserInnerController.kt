package com.idrsys.ailis.fosales.adapter.web

import com.idrsys.ailis.fosales.application.dto.inner.HpLoginUserAuthInfoResponse
import com.idrsys.ailis.fosales.application.service.HpLoginUserInnerService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException

@RestController
@RequestMapping("/api/inner/hp-login-users")
@Tag(name = "HpLoginUserInnerController", description = "홈페이지 로그인 사용자 내부 API Controller")
class HpLoginUserInnerController(
    private val hpLoginUserInnerService: HpLoginUserInnerService
) {

    @GetMapping("/authinfo")
    @Operation(summary = "getHpLoginUserAuthInfo", description = "홈페이지 로그인 사용자 인증정보 조회")
    suspend fun getHpLoginUserAuthInfo(
        @RequestParam username: String
    ): HpLoginUserAuthInfoResponse {
        return hpLoginUserInnerService.getAuthInfo(username)
            ?: throw ResponseStatusException(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다.")
    }
}
