package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.tstAmend.TstAmendConfirmCommand
import com.idrsys.ailis.req.application.dto.request.tstAmend.TstAmendRejectCommand
import com.idrsys.ailis.req.application.dto.request.tstAmend.TstAmendSearchParam
import com.idrsys.ailis.req.application.dto.response.TstAmendDetailResponse
import com.idrsys.ailis.req.application.dto.response.TstAmendListResponse
import com.idrsys.ailis.req.application.usecase.TstAmendUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/tst/amends")
@Tag(name = "TstAmendController", description = "마감후수정관리 Controller")
class TstAmendController(
    private val tstAmendUseCase: TstAmendUseCase,
) {

    @GetMapping
    @Operation(summary = "getAmendList", description = "마감후수정 목록 조회")
    suspend fun getAmendList(
        @ParameterObject @Parameter(hidden = true) searchParam: TstAmendSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable,
    ): Page<TstAmendListResponse> {
        return tstAmendUseCase.getAmendList(searchParam, pageable)
    }

    @GetMapping("/{amendId}")
    @Operation(summary = "getAmendDetail", description = "마감후수정 상세 조회")
    suspend fun getAmendDetail(
        @PathVariable amendId: String,
    ): TstAmendDetailResponse {
        return tstAmendUseCase.getAmendDetail(amendId)
    }

    @PostMapping("/{amendId}/confirm")
    @Operation(summary = "confirmAmend", description = "마감후수정 승인 (환자정보 반영)")
    suspend fun confirmAmend(
        @PathVariable amendId: String,
        @RequestBody command: TstAmendConfirmCommand,
        @RequestHeader("X-Admin-Id", required = false) adminId: String = "SYSTEM",
    ) {
        tstAmendUseCase.confirmAmend(amendId, adminId, command)
    }

    @PostMapping("/{amendId}/reject")
    @Operation(summary = "rejectAmend", description = "마감후수정 반려")
    suspend fun rejectAmend(
        @PathVariable amendId: String,
        @RequestBody command: TstAmendRejectCommand,
        @RequestHeader("X-Admin-Id", required = false) adminId: String = "SYSTEM",
    ) {
        tstAmendUseCase.rejectAmend(amendId, adminId, command)
    }
}
