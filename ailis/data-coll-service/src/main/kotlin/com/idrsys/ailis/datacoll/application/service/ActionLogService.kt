package com.idrsys.ailis.datacoll.application.service

import com.idrsys.ailis.datacoll.application.dto.ActionLogDto
import com.idrsys.ailis.datacoll.application.required.external.ActionLogPort
import com.idrsys.ailis.datacoll.application.usecase.ActionLogUseCase
import org.springframework.stereotype.Service

@Service
class ActionLogService(private val actionLogPort: ActionLogPort) : ActionLogUseCase {
    override suspend fun saveActionLog(actionLog: ActionLogDto) {
        actionLogPort.save(actionLog)
    }
}
