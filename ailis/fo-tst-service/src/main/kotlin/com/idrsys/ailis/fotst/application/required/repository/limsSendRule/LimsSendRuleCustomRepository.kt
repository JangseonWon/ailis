package com.idrsys.ailis.fotst.application.required.repository.limsSendRule

import com.idrsys.ailis.fotst.application.dto.query.LimsSendRuleInfo

interface LimsSendRuleCustomRepository {
    suspend fun findRulesByTstCds(tstCds: List<String>): List<LimsSendRuleInfo>
}
