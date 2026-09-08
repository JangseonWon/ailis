package com.idrsys.ailis.fotst.adapter.web

import com.idrsys.ailis.fotst.application.dto.query.LimsSendRuleInfo
import com.idrsys.ailis.fotst.application.usecase.LimsSendRuleUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/fo-req/rbs")
@Tag(name = "LimsSendRuleController", description = "LIMS 전송 필수값 룰 Controller")
class LimsSendRuleController(
    private val limsSendRuleUseCase: LimsSendRuleUseCase
) {

    @GetMapping("/lims-send-rules")
    @Operation(summary = "getLimsSendRules", description = "검사코드별 LIMS 전송 필수값 룰 조회")
    suspend fun getLimsSendRules(
        @RequestParam tstCds: List<String>
    ): List<LimsSendRuleInfo> {
        return limsSendRuleUseCase.getRulesByTstCds(tstCds)
    }
}
