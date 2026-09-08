package com.idrsys.ailis.fosales.adapter.web

import com.idrsys.ailis.fosales.application.dto.inner.HpLoginUserResponse
import com.idrsys.ailis.fosales.application.dto.request.HpLoginUserCommand
import com.idrsys.ailis.fosales.application.service.HpLoginUserService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/custs/hp-login-user")
@Tag(name = "HpLoginUserController", description = "홈페이지 로그인 사용자 API Controller")
class HpLoginUserController(
    private val hpLoginUserService: HpLoginUserService,
) {

    @GetMapping
    @Operation(summary = "getHpLoginUserList", description = "홈페이지 로그인 사용자 목록 조회")
    suspend fun getHpLoginUserList(
        @RequestHeader("X-Auth-CustCd") custCd: String,
        @RequestParam(required = false) loginNm: String?,
        @RequestParam(required = false) loginId: String?,
        @RequestParam(required = false) useYn: Boolean?,
        @PageableDefault(size = 20) pageable: Pageable,
    ): Page<HpLoginUserResponse> {
        return hpLoginUserService.getHpLoginUserPage(custCd, loginNm, loginId, useYn, pageable)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "createHpLoginUser", description = "홈페이지 로그인 사용자 등록")
    suspend fun createHpLoginUser(
        @RequestHeader("X-Auth-CustCd") custCd: String,
        @RequestHeader("X-Auth-UserId") userId: String,
        @RequestBody command: HpLoginUserCommand,
    ): HpLoginUserResponse {
        return hpLoginUserService.createHpLoginUser(custCd, command, userId)
    }

    @PutMapping("/{hpLoginUserId}")
    @Operation(summary = "updateHpLoginUser", description = "홈페이지 로그인 사용자 수정")
    suspend fun updateHpLoginUser(
        @PathVariable hpLoginUserId: String,
        @RequestHeader("X-Auth-UserId") userId: String,
        @RequestBody command: HpLoginUserCommand,
    ): HpLoginUserResponse {
        return hpLoginUserService.updateHpLoginUser(hpLoginUserId, command, userId)
    }

    @DeleteMapping("/{hpLoginUserId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "deleteHpLoginUser", description = "홈페이지 로그인 사용자 삭제")
    suspend fun deleteHpLoginUser(
        @PathVariable hpLoginUserId: String,
    ) {
        hpLoginUserService.deleteHpLoginUser(hpLoginUserId)
    }
}
