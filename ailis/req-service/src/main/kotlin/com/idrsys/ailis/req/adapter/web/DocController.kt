package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.doc.DocSearchParam
import com.idrsys.ailis.req.application.dto.response.DocListResponse
import com.idrsys.ailis.req.application.usecase.DocUseCase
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
@RequestMapping("/api/rbs/doc")
@Tag(name = "DocController", description = "문서 Controller")
class DocController(
    private val docUseCase: DocUseCase
) {
    @GetMapping
    @Operation(summary = "getDocPage", description = "문서 관리 목록")
    suspend fun getDocList(
        @ParameterObject @Parameter(hidden = true) searchParam: DocSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<DocListResponse> {
        return docUseCase.getDocPage(searchParam, pageable)
    }
}
