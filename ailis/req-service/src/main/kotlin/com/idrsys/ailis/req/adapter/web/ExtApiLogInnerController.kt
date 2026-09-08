package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.extApiLog.ExtApiLogSaveCommand
import com.idrsys.ailis.req.application.usecase.ExtApiLogInnerUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/inner/ext-api-logs")
@Tag(name = "ExtApiLogInnerController", description = "외부 I/F API 호출 이력 Inner API")
class ExtApiLogInnerController(
    private val extApiLogInnerUseCase: ExtApiLogInnerUseCase
) {

    @Operation(summary = "외부 I/F API 호출 이력 저장")
    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    suspend fun save(@RequestBody command: ExtApiLogSaveCommand) {
        extApiLogInnerUseCase.save(command)
    }
}
