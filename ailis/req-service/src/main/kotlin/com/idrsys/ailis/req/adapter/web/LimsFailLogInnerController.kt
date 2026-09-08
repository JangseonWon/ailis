package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.inner.LimsFailLogSaveCommand
import com.idrsys.ailis.req.application.usecase.LimsFailLogUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/inner/rbs/lims-fail-logs")
@Tag(name = "LimsFailLogInnerController", description = "LIMS 전송 실패 로그 Inner API (for data-coll-service)")
class LimsFailLogInnerController(
    private val limsFailLogUseCase: LimsFailLogUseCase
) {

    @Operation(summary = "LIMS 전송 실패 로그 저장")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    suspend fun saveLimsFailLogs(
        @RequestBody commands: List<LimsFailLogSaveCommand>
    ) {
        limsFailLogUseCase.saveLimsFailLogs(commands)
    }
}
