package com.idrsys.ailis.req.application.required.repository.limsSendRule

import com.idrsys.ailis.req.application.dto.query.LimsSendRuleInfo

interface LimsSendRuleCustomRepository {
    suspend fun findAllRules(): List<LimsSendRuleInfo>
}
