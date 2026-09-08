package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.query.LimsSendRuleInfo
import com.idrsys.ailis.req.application.usecase.LimsSendRuleUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/inner/rbs/lims-send-rules")
@Tag(name = "LimsSendRuleInnerController", description = "LIMS 전송 규칙 Inner API (for data-coll-service)")
class LimsSendRuleInnerController(
    private val limsSendRuleUseCase: LimsSendRuleUseCase
) {

    @Operation(summary = "LIMS 전송 규칙 전체 조회")
    @GetMapping
    suspend fun getAllRules(): List<LimsSendRuleInfo> {
        return limsSendRuleUseCase.getAllRules()
    }
}
