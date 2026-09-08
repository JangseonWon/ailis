package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.limsFail.LimsFailLogSearchParam
import com.idrsys.ailis.req.application.dto.request.limsFail.LimsFailRetryCommand
import com.idrsys.ailis.req.application.dto.response.LimsFailLogResponse
import com.idrsys.ailis.req.application.usecase.LimsFailLogUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/rbs/lims-fail-logs")
@Tag(name = "LimsFailLogController", description = "LIMS 전송 실패 로그 Controller")
class LimsFailLogController(
    private val limsFailLogUseCase: LimsFailLogUseCase
) {

    @GetMapping
    @Operation(summary = "LIMS 전송 실패 로그 목록 조회")
    suspend fun getLimsFailLogPage(
        @ParameterObject @Parameter(hidden = true) param: LimsFailLogSearchParam,
        @PageableDefault(page = 0, size = 20) pageable: Pageable
    ): Page<LimsFailLogResponse> {
        return limsFailLogUseCase.getLimsFailLogPage(param, pageable)
    }

    @GetMapping("/retry-count")
    @Operation(summary = "재전송 대상 건수 조회 (전체 재전송 confirm 용)")
    suspend fun getRetryCount(
        @RequestParam startReqDt: String,
        @RequestParam endReqDt: String
    ): Long {
        return limsFailLogUseCase.countUnresolvedByReqDt(startReqDt, endReqDt)
    }

    @PostMapping("/retry")
    @Operation(summary = "LIMS 실패 건 재전송 (선택 또는 전체)")
    suspend fun retryLimsFailLogs(
        @RequestBody command: LimsFailRetryCommand
    ) {
        limsFailLogUseCase.retryLimsFailLogs(command)
    }
}
