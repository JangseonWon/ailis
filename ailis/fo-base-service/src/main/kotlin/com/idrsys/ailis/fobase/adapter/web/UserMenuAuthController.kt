package com.idrsys.ailis.fobase.adapter.web

import com.idrsys.ailis.fobase.application.dto.request.user.UserMenuAuthSearchParam
import com.idrsys.ailis.fobase.application.dto.response.UserMenuAuthResponse
import com.idrsys.ailis.fobase.application.usecase.UserMenuAuthUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/users/auth/menus")
@Tag(name = "UserMenuAuthController", description = "사용자 메뉴 권한 Controller")
class UserMenuAuthController(
    private val userMenuAuthUseCase: UserMenuAuthUseCase
) {
    @GetMapping
    @Operation(summary = "searchUserMenuAuth", description = "사용자 메뉴 권한 목록 조회")
    suspend fun searchUserMenuAuth(
        @ParameterObject @Parameter(hidden = true) searchParam: UserMenuAuthSearchParam,
        @PageableDefault(page = 0, size = 20) pageable: Pageable
    ): Page<UserMenuAuthResponse> {
        return userMenuAuthUseCase.search(searchParam, pageable)
    }
}
