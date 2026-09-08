package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.spcm.SpcmSearchParam
import com.idrsys.ailis.req.application.dto.response.SpcmListResponse
import com.idrsys.ailis.req.application.usecase.SpcmUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/rbs/spcm")
@Tag(name = "SpcmController", description = "검체 Controller")
class SpcmController(
    private val spcmUseCase: SpcmUseCase
) {
    @GetMapping
    @Operation(summary = "getSpcmPage", description = "검체 관리 목록")
    suspend fun getSpcmList(
        @ParameterObject @Parameter(hidden = true) searchParam: SpcmSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<SpcmListResponse> {
        return spcmUseCase.getSpcmPage(searchParam, pageable)
    }
}
