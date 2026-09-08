package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.linkInfo.LinkInfoSearchParam
import com.idrsys.ailis.req.application.dto.response.LinkInfoListResponse
import com.idrsys.ailis.req.application.usecase.LinkInfoUseCase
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
@RequestMapping("/api/rup/link-info")
@Tag(name = "LinkInfoController", description = "연동정보 Controller")
class LinkInfoController(
    private val linkInfoUseCase: LinkInfoUseCase
) {
    @GetMapping
    @Operation(summary = "getLinkInfoPage", description = "연동정보 관리 목록")
    suspend fun getLinkInfoList(
        @ParameterObject @Parameter(hidden = true) searchParam: LinkInfoSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<LinkInfoListResponse> {
        return linkInfoUseCase.getLinkInfoPage(searchParam, pageable)
    }
}
