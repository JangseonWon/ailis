package com.idrsys.ailis.fobase.adapter.web

import com.idrsys.ailis.fobase.application.dto.request.system.SysCodeAutoCompleteParam
import com.idrsys.ailis.fobase.application.dto.request.system.SysCodeRegisterCommand
import com.idrsys.ailis.fobase.application.dto.request.system.SysCodeSearchParam
import com.idrsys.ailis.fobase.application.dto.request.system.SysCodeUpdateCommand
import com.idrsys.ailis.fobase.application.dto.response.SysCodeAutoCompleteResponse
import com.idrsys.ailis.fobase.application.dto.response.SysCodeResponse
import com.idrsys.ailis.fobase.application.usecase.SysCodeUseCase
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
@RequestMapping("/api/system-codes")
@Tag(name = "SysCodeController", description = "시스템 코드 Controller")
class SysCodeController (
    private val sysCodeUseCase: SysCodeUseCase
) {
    @GetMapping
    @Operation(summary = "systemCategory Page", description = "시스템 코드 목록 조회")
    suspend fun getSysCodeList(
        @ParameterObject searchParam: SysCodeSearchParam,
        @ParameterObject @PageableDefault(page = 0, size = 20) pageable: Pageable
    ): Page<SysCodeResponse> {
        return sysCodeUseCase.searchSysCodes(searchParam, pageable)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "registerCateCode", description = "시스템 코드 등록")
    suspend fun registerSysCode(
        @RequestBody command: SysCodeRegisterCommand, @JwtAuthorization auth: AuthenticationAdmin
    ): SysCodeResponse {
        return sysCodeUseCase.registerSysCode(command, auth.adminId)
    }

    @PutMapping("/{cd}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "updateCateCode", description = "시스템 코드 수정")
    suspend fun updateSysCode(
        @PathVariable cd: String,
        @RequestBody command: SysCodeUpdateCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): SysCodeResponse {
        return sysCodeUseCase.updateSysCode(cd, command, auth.adminId)
    }

    @GetMapping("/by-cates")
    @Operation(summary = "getChildrenSystemCodes", description = "상위 코드별 하위 시스템 코드 목록 조회")
    suspend fun getChildrenSystemCodes(
        @RequestParam cateCds: List<String>
    ): Map<String, List<SysCodeResponse>> {
        return sysCodeUseCase.searchChildrenSysCodes(cateCds)
    }

    @GetMapping("/{cateCd}/auto-complete")
    @Operation(summary = "autoCompleteSysCodes", description = "시스템 코드 자동완성")
    fun autoCompleteSysCodes(
        @PathVariable cateCd: String,
        @ParameterObject searchParam: SysCodeAutoCompleteParam
    ): Flow<SysCodeAutoCompleteResponse> {
        return sysCodeUseCase.autoCompleteSysCodes(cateCd, searchParam)
    }
}