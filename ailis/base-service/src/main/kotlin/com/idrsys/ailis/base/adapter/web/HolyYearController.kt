package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearSearchParam
import com.idrsys.ailis.base.application.dto.response.HolyYearResponse
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import com.idrsys.ailis.base.application.usecase.HolyYearUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springframework.web.bind.annotation.GetMapping
import org.springdoc.core.annotations.ParameterObject

@RestController
@RequestMapping("/api/holy-year")
@Tag(name = "HolyYearController", description = "연도별 공휴일 Controller")
class HolyYearController(
    private val holyYearUseCase: HolyYearUseCase
) {
    @GetMapping
    @Operation(summary = "findAllHolyYear", description = "연도별공휴일 조회" )
    fun findAll(
        @ParameterObject param: HolyYearSearchParam
    ): Flow<HolyYearResponse> {
        return holyYearUseCase.findAll(param)
    }
}
