package com.idrsys.ailis.fobase.adapter.web

import com.idrsys.ailis.fobase.application.dto.request.system.SysCodeSearchParam
import com.idrsys.ailis.fobase.application.dto.response.SysCodeResponse
import com.idrsys.ailis.fobase.application.usecase.SysCodeUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/inner/system-codes")
@Tag(name = "SysCodeController", description = "시스템 코드 Controller")
class SysCodeInnerController (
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

    @GetMapping("/by-cates")
    @Operation(summary = "getChildrenSystemCodes", description = "상위 코드별 하위 시스템 코드 목록 조회")
    suspend fun getChildrenSystemCodes(
        @RequestParam cateCds: List<String>
    ): Map<String, List<SysCodeResponse>> {
        return sysCodeUseCase.searchChildrenSysCodes(cateCds)
    }
}