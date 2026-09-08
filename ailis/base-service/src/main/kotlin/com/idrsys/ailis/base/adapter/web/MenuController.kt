package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.request.menu.MenuRegisterCommand
import com.idrsys.ailis.base.application.dto.request.menu.MenuUpdateCommand
import com.idrsys.ailis.base.application.dto.response.MenuDetailResponse
import com.idrsys.ailis.base.application.dto.response.MenuTreeResponse
import com.idrsys.ailis.base.application.usecase.MenuUseCase
import com.idrsys.ailis.base.domain.model.Menu
import com.idrsys.ailis.base.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/menus")
@Tag(name = "MenuController", description = "메뉴 Controller")
class MenuController(
    private val menuUseCase: MenuUseCase
) {

    @GetMapping
    @Operation(summary = "findAllMenusAsTree", description = "메뉴 트리 목록 조회")
    suspend fun findAllMenusAsTree(): List<MenuTreeResponse> {
        return menuUseCase.findAllAsTree()
    }

    @GetMapping("/my-menu")
    @Operation(summary = "findMyMenuTree", description = "로그인한 사용자의 권한별 메뉴 트리 조회")
    suspend fun findMyMenuTree(
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): List<MenuTreeResponse> {
        return menuUseCase.findMyMenuTree(auth.adminId)
    }


    @GetMapping("/{menuId}")
    @Operation(summary = "findMenuById", description = "메뉴 상세 조회")
    suspend fun findMenuById(
        @PathVariable menuId: Long
    ): MenuDetailResponse {
        return menuUseCase.findMenuById(menuId)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "registerMenu", description = "메뉴 등록")
    suspend fun registerMenu(
        @RequestBody command: MenuRegisterCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): Menu {
        return menuUseCase.registerMenu(command, auth.adminId)
    }

    @PutMapping("/{menuId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "updateMenu", description = "메뉴 수정")
    suspend fun updateMenu(
        @PathVariable menuId: Long,
        @RequestBody command: MenuUpdateCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): Menu {
        return menuUseCase.updateMenu(menuId, command, auth.adminId)
    }

    @DeleteMapping("/{menuId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "deleteMenu", description = "메뉴 삭제")
    suspend fun deleteMenu(
        @PathVariable menuId: Long,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ) {
        menuUseCase.deleteMenu(menuId, auth.adminId)
    }
}
