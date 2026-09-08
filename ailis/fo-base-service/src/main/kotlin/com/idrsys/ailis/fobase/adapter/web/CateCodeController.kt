package com.idrsys.ailis.fobase.adapter.web

import com.idrsys.ailis.fobase.application.dto.request.category.CateCodeRegisterCommand
import com.idrsys.ailis.fobase.application.dto.request.category.CateCodeSearchParam
import com.idrsys.ailis.fobase.application.dto.request.category.CateCodeUpdateCommand
import com.idrsys.ailis.fobase.application.dto.response.CateCodeResponse
import com.idrsys.ailis.fobase.application.dto.response.SysCodeResponse
import com.idrsys.ailis.fobase.application.usecase.CateCodeUseCase
import com.idrsys.ailis.fobase.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/cate_codes")
@Tag(name = "CateCodeController", description = "시스템 분류 코드 Controller")
class CateCodeController (
    private val cateCodeUseCase: CateCodeUseCase
) {
    @GetMapping
    @Operation(summary = "systemCategory Page", description = "시스템 분류 코드 목록 조회")
    suspend fun getCateCodeList(
        @ParameterObject param: CateCodeSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<CateCodeResponse> {
        return cateCodeUseCase.searchCateCodes(param, pageable)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "registerCateCode", description = "시스템 분류 코드 등록")
    suspend fun registerCateCode(
        @RequestBody command: CateCodeRegisterCommand, @JwtAuthorization auth: AuthenticationAdmin
    ): CateCodeResponse {
        return cateCodeUseCase.registerCateCode(command, auth.adminId)
    }

    @PutMapping("/{cateCd}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "updateCateCode", description = "시스템 분류 코드 수정")
    suspend fun updateCateCode(
        @PathVariable cateCd: String,
        @RequestBody command: CateCodeUpdateCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): CateCodeResponse {
        return cateCodeUseCase.updateCateCode(cateCd, command, auth.adminId)
    }

    @GetMapping("/{cateCd}/system-codes")
    @Operation(summary = "systemCategory SubCode Page", description = "시스템 분류 코드 별 하위코드 조회")
    suspend fun getCateSubCodeList(
        @PathVariable cateCd: String,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<SysCodeResponse> {
        return cateCodeUseCase.searchCateSubCodes(cateCd, pageable)
    }
}