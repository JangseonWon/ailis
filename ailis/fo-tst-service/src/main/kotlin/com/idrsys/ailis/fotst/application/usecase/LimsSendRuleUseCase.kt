package com.idrsys.ailis.fotst.application.usecase

import com.idrsys.ailis.fotst.application.dto.query.LimsSendRuleInfo
import com.idrsys.ailis.fotst.application.dto.request.tstRequest.TstRequestSaveCommand

interface LimsSendRuleUseCase {
    suspend fun getRulesByTstCds(tstCds: List<String>): List<LimsSendRuleInfo>
    suspend fun validateAndThrow(command: TstRequestSaveCommand)
}
