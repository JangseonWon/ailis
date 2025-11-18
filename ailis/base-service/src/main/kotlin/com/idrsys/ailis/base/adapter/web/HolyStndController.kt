package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.request.holyStnd.HolyStndSearchParam
import com.idrsys.ailis.base.application.dto.response.HolyStndResponse
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import com.idrsys.ailis.base.application.usecase.HolyStndUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springframework.web.bind.annotation.GetMapping
import org.springdoc.core.annotations.ParameterObject

@RestController
@RequestMapping("/api/holy-stnd")
@Tag(name = "HolyStndController", description = "기준 공휴일 Controller")
class HolyStndController(
    private val holyStndUseCase: HolyStndUseCase
) {
    @GetMapping
    @Operation(summary = "findAllholyStnd", description = "기준공휴일 조회" )
    fun findAll(
        @ParameterObject param: HolyStndSearchParam
    ): Flow<HolyStndResponse> {
        return holyStndUseCase.findAll(param)
    }


}
