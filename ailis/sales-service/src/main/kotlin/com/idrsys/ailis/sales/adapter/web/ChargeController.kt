package com.idrsys.ailis.sales.adapter.web

import com.idrsys.ailis.sales.application.dto.request.charge.ChargeCommand
import com.idrsys.ailis.sales.application.dto.request.charge.ChargeSearchParam
import com.idrsys.ailis.sales.application.dto.response.ChargeResponse
import com.idrsys.ailis.sales.application.usecase.charge.ChargeUseCase
import com.idrsys.ailis.sales.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/custs/charges")
@Tag(name = "ChargeController", description = "고객 수가 관리 Controller")
class ChargeController(
    private val chargeUseCase: ChargeUseCase,
) {

    @GetMapping("/list")
    @Operation(summary = "getCharges", description = "고객 수가관리 목록")
    suspend fun getCharges(
        @ParameterObject @Parameter(hidden = true) searchParam: ChargeSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<ChargeResponse> {
        return chargeUseCase.getChargePage(searchParam, pageable)
    }

    @GetMapping("/{custChargeId}")
    @Operation(summary = "getCharge", description = "고객 수가 상세 조회")
    suspend fun getCharge(
        @PathVariable custChargeId: String
    ): ChargeResponse {
        return chargeUseCase.getCharge(custChargeId)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "createCharge", description = "고객 수가 등록")
    suspend fun createCharge(
        @RequestBody command: ChargeCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): ChargeResponse {
        return chargeUseCase.createCharge(command, auth.adminId)
    }

    @PutMapping("/{custChargeId}")
    @Operation(summary = "updateCharge", description = "고객 수가 수정")
    suspend fun updateCharge(
        @PathVariable custChargeId: String,
        @RequestBody command: ChargeCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): ChargeResponse {
        return chargeUseCase.updateCharge(custChargeId, command, auth.adminId)
    }

    @DeleteMapping("/{custChargeId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "deleteCharge", description = "고객 수가 삭제")
    suspend fun deleteCharge(
        @PathVariable custChargeId: String
    ) {
        chargeUseCase.deleteCharge(custChargeId)
    }
}
