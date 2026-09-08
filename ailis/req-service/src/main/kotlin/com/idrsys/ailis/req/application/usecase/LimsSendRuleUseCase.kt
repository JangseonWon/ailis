package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.query.LimsSendRuleInfo

interface LimsSendRuleUseCase {
    suspend fun getAllRules(): List<LimsSendRuleInfo>
}
