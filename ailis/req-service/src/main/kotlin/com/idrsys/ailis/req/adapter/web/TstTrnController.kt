package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.tstTrn.TstTrnSearchParam
import com.idrsys.ailis.req.application.dto.response.TstTrnListResponse
import com.idrsys.ailis.req.application.usecase.TstTrnUseCase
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
@RequestMapping("/api/rbs/tst-trn")
@Tag(name = "TstTrnController", description = "검사전송 Controller")
class TstTrnController(
    private val tstTrnUseCase: TstTrnUseCase
) {
    @GetMapping
    @Operation(summary = "getTstTrnPage", description = "검사전송 관리 목록")
    suspend fun getTstTrnList(
        @ParameterObject @Parameter(hidden = true) searchParam: TstTrnSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<TstTrnListResponse> {
        return tstTrnUseCase.getTstTrnPage(searchParam, pageable)
    }
}
