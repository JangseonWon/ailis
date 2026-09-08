package com.idrsys.ailis.fobase.adapter.web

import com.idrsys.ailis.fobase.application.dto.request.holyYear.HolyYearSearchParam
import com.idrsys.ailis.fobase.application.dto.response.HolyYearResponse
import com.idrsys.ailis.fobase.application.usecase.HolyYearUseCase
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springdoc.core.annotations.ParameterObject
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/holy-year")
@Tag(name = "HolyYearController", description = "연도별 공휴일 Controller")
class HolyYearController(
    private val holyYearUseCase: HolyYearUseCase
) {

    @GetMapping
    fun findAll(
        @ParameterObject param: HolyYearSearchParam
    ): Flow<HolyYearResponse> {
        return holyYearUseCase.findAll(param)
    }
}
