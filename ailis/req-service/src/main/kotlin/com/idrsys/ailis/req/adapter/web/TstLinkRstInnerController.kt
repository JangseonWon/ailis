package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.tstLinkRst.TstLinkRstSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstLinkRst.TstLinkRstSearchParam
import com.idrsys.ailis.req.application.dto.response.TstLinkRstResponse
import com.idrsys.ailis.req.application.usecase.TstLinkRstInnerUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/inner/rbs/tst-link-rsts")
@Tag(name = "TstLinkRstInnerController", description = "BI 파일 결과 링크 Inner API Controller")
class TstLinkRstInnerController(
    private val tstLinkRstInnerUseCase: TstLinkRstInnerUseCase
) {

    @Operation(summary = "BI 파일 결과 링크 목록 조회")
    @GetMapping
    suspend fun getList(
        @ParameterObject searchParam: TstLinkRstSearchParam
    ): List<TstLinkRstResponse> {
        return tstLinkRstInnerUseCase.getList(searchParam)
    }

    @Operation(summary = "BI 파일 결과 링크 저장")
    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    suspend fun save(@RequestBody command: TstLinkRstSaveCommand) {
        tstLinkRstInnerUseCase.save(command)
    }
}
