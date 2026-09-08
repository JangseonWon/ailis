package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.refItem.RefItemSearchParam
import com.idrsys.ailis.req.application.dto.response.RefItemListResponse
import com.idrsys.ailis.req.application.usecase.RefItemUseCase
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
@RequestMapping("/api/rbs/ref-item")
@Tag(name = "RefItemController", description = "참고치 Controller")
class RefItemController(
    private val refItemUseCase: RefItemUseCase
) {
    @GetMapping
    @Operation(summary = "getRefItemPage", description = "참고치 관리 목록")
    suspend fun getRefItemList(
        @ParameterObject @Parameter(hidden = true) searchParam: RefItemSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<RefItemListResponse> {
        return refItemUseCase.getRefItemPage(searchParam, pageable)
    }
}
