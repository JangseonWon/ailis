package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearImportCommand
import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearRegisterCommand
import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearSearchParam
import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearUpdateCommand
import com.idrsys.ailis.base.application.dto.response.HolyYearImportResponse
import com.idrsys.ailis.base.application.dto.response.HolyYearResponse
import com.idrsys.ailis.base.application.usecase.HolyYearUseCase
import com.idrsys.ailis.base.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import kotlinx.coroutines.flow.Flow
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/holy-year")
@Tag(name = "HolyYearController", description = "연도별 공휴일 Controller")
class HolyYearController(
    private val holyYearUseCase: HolyYearUseCase
) {
    @GetMapping
    @Operation(summary = "findAllHolyYear", description = "연도별공휴일 조회")
    fun findAll(
        @ParameterObject param: HolyYearSearchParam
    ): Flow<HolyYearResponse> {
        return holyYearUseCase.findAll(param)
    }

    @GetMapping("/page")
    @Operation(summary = "getHolyYearPage", description = "연도별공휴일 페이지 조회")
    suspend fun getPage(
        @ParameterObject param: HolyYearSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable
    ): Page<HolyYearResponse> {
        return holyYearUseCase.getPage(param, pageable)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "registerHolyYear", description = "연도별공휴일 등록")
    suspend fun register(
        @Valid @RequestBody command: HolyYearRegisterCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): HolyYearResponse {
        return holyYearUseCase.register(command, auth.adminId)
    }

    @PutMapping("/{holyId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "updateHolyYear", description = "연도별공휴일 수정")
    suspend fun update(
        @PathVariable holyId: Long,
        @Valid @RequestBody command: HolyYearUpdateCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): HolyYearResponse {
        return holyYearUseCase.update(holyId, command, auth.adminId)
    }

    @DeleteMapping("/{holyId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "deleteHolyYear", description = "연도별공휴일 삭제")
    suspend fun delete(
        @PathVariable holyId: Long,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ) {
        holyYearUseCase.delete(holyId)
    }

    @PostMapping("/import")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "importHolyYear", description = "한국천문연구원 특일정보 API로 연도별공휴일 일괄 가져오기")
    suspend fun import(
        @Valid @RequestBody command: HolyYearImportCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ): HolyYearImportResponse {
        return holyYearUseCase.importHolidays(command, auth.adminId)
    }
}
