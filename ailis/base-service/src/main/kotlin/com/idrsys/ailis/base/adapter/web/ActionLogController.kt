package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.request.actionlog.ActionLogSearchParam
import com.idrsys.ailis.base.application.dto.response.ActionLogResponse
import com.idrsys.ailis.base.application.usecase.ActionLogUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api")
@Tag(name = "ActionLogController", description = "활동로그 Controller")
class ActionLogController(
    private val actionLogUseCase: ActionLogUseCase
) {

    @GetMapping("/action-logs")
    @Operation(summary = "searchActionLogs", description = "사용자활동로그 목록 조회")
    suspend fun searchActionLogs(
        @ParameterObject param: ActionLogSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<ActionLogResponse> {
        return actionLogUseCase.searchActionLogs(param, pageable)
    }
}
