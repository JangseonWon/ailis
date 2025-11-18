package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.request.bzstnd.BzStndCodeRegisterCommand
import com.idrsys.ailis.base.application.dto.request.bzstnd.BzStndCodeSearchParam
import com.idrsys.ailis.base.application.dto.request.bzstnd.BzStndCodeUpdateCommand
import com.idrsys.ailis.base.application.dto.response.BzStndCodeResponse
import com.idrsys.ailis.base.application.usecase.BzStndCodeUseCase
import com.idrsys.ailis.base.domain.model.BzStndCode
import com.idrsys.ailis.base.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springdoc.core.annotations.ParameterObject
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/business-codes")
@Tag(name = "BzStndCodeController", description = "업무 기준 코드 Controller" )
class BzStndCodeController(
    private val bzStndCodeUseCase: BzStndCodeUseCase,
) {
    @GetMapping
    @Operation(summary = "getBzStndCodesList", description = "업무 기준 코드 목록 리스트 조회")
    suspend fun getBzStndCodeList(
        @ParameterObject param: BzStndCodeSearchParam
    ): Flow<BzStndCode> {
        return bzStndCodeUseCase.getBzStndCodeList(param)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "registerBzStndCode", description = "업무 기준 코드 등록")
    suspend fun registerBzStndCode(
        @RequestBody command: BzStndCodeRegisterCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): BzStndCodeResponse {
        return bzStndCodeUseCase.registerBzStndCode(command, auth.adminId)
    }

    @PutMapping("/{cateCd}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "updateBzStndCode", description = "업무 기준 코드 수정")
    suspend fun updateBzStndCode(
        @PathVariable cateCd: String,
        @RequestBody command: BzStndCodeUpdateCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): BzStndCodeResponse {
        return bzStndCodeUseCase.updateBzStndCode(cateCd, command, auth.adminId)
    }
}
