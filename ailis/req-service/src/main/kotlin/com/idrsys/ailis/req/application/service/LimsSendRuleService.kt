package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.LimsSendRuleInfo
import com.idrsys.ailis.req.application.required.repository.limsSendRule.LimsSendRuleCustomRepository
import com.idrsys.ailis.req.application.usecase.LimsSendRuleUseCase
import org.springframework.stereotype.Service

@Service
class LimsSendRuleService(
    private val limsSendRuleCustomRepository: LimsSendRuleCustomRepository
) : LimsSendRuleUseCase {

    override suspend fun getAllRules(): List<LimsSendRuleInfo> {
        return limsSendRuleCustomRepository.findAllRules()
    }
}
