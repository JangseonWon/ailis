package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.amtChg.AmtChgApproveRequest
import com.idrsys.ailis.req.application.dto.request.amtChg.AmtChgRegisterCommand
import com.idrsys.ailis.req.application.dto.request.amtChg.AmtChgSearchParam
import com.idrsys.ailis.req.application.dto.request.amtChg.AmtChgUpdateCommand
import com.idrsys.ailis.req.application.dto.response.AmtChgDetailResponse
import com.idrsys.ailis.req.application.dto.response.AmtChgListResponse
import com.idrsys.ailis.req.application.dto.response.ApprovalLineResponse
import com.idrsys.ailis.req.application.usecase.AmtChgUseCase
import com.idrsys.ailis.req.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/rbs/amt-change")
@Tag(name = "AmtChgController", description = "금액변경 Controller")
class AmtChgController(
    private val amtChgUseCase: AmtChgUseCase
) {
    @GetMapping
    @Operation(summary = "getAmtChgPage", description = "시검/취소 관리 목록")
    suspend fun getAmtChgList(
        @ParameterObject @Parameter(hidden = true) searchParam: AmtChgSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): Page<AmtChgListResponse> {
        return amtChgUseCase.getAmtChgPage(searchParam, pageable, auth.adminId, auth.roleCodes)
    }

    @GetMapping("/{amtChgId}")
    @Operation(summary = "getAmtChgDetail", description = "시검/취소 상세 조회")
    suspend fun getAmtChgDetail(
        @PathVariable amtChgId: String
    ): AmtChgDetailResponse {
        return amtChgUseCase.getAmtChgDetail(amtChgId)
    }

    @PostMapping
    @Operation(summary = "registerAmtChg", description = "시검/취소 신규 등록")
    suspend fun registerAmtChg(
        @RequestBody command: AmtChgRegisterCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): String {
        return amtChgUseCase.registerAmtChg(command, auth.adminId)
    }

    @PutMapping("/{amtChgId}")
    @Operation(summary = "updateAmtChg", description = "시검/취소 수정 (LAST_T 상태에서만 가능)")
    suspend fun updateAmtChg(
        @PathVariable amtChgId: String,
        @RequestBody command: AmtChgUpdateCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ) {
        amtChgUseCase.updateAmtChg(amtChgId, command, auth.adminId)
    }

    @DeleteMapping("/{amtChgId}")
    @Operation(summary = "deleteAmtChg", description = "시검/취소 삭제")
    suspend fun deleteAmtChg(
        @PathVariable amtChgId: String,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ) {
        amtChgUseCase.deleteAmtChg(amtChgId, auth.adminId, auth.roleCodes)
    }

    @PostMapping("/request-approval")
    @Operation(summary = "requestApproval", description = "시검/취소 결재 요청")
    suspend fun requestApproval(
        @RequestParam amtChgId: String,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ) {
        amtChgUseCase.requestApproval(amtChgId, auth.adminId)
    }

    @PostMapping("/approve")
    @Operation(summary = "approveAmtChg", description = "승인")
    suspend fun approveAmtChg(
        @RequestBody request: AmtChgApproveRequest,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ) {
        amtChgUseCase.approveAmtChg(request.amtChgId, request.apprMemo, auth.adminId)
    }

    @GetMapping("/apprLine")
    @Operation(summary = "getApprovalLine", description = "승인라인 조회")
    suspend fun getApprovalLine(
        @RequestParam userId: String,
        @RequestParam apprDocTypeCd: String
    ): List<ApprovalLineResponse> {
        return amtChgUseCase.getApprovalLine(userId, apprDocTypeCd)
    }
}
