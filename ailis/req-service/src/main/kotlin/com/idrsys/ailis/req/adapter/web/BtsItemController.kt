package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.btsItem.BtsItemSearchParam
import com.idrsys.ailis.req.application.dto.response.BtsItemSimpleResponse
import com.idrsys.ailis.req.application.usecase.BtsItemUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/rbs/bts-item")
@Tag(name = "BtsItemController", description = "검사종목 Controller")
class BtsItemController(
    private val btsItemUseCase: BtsItemUseCase
) {
    @GetMapping("/simple")
    @Operation(summary = "getBtsItemSimpleList", description = "검사종목 간단 목록 조회")
    suspend fun getBtsItemSimpleList(
        @ParameterObject @Parameter(hidden = true) searchParam: BtsItemSearchParam
    ): List<BtsItemSimpleResponse> {
        return btsItemUseCase.getBtsItemSimpleList(searchParam)
    }
}
