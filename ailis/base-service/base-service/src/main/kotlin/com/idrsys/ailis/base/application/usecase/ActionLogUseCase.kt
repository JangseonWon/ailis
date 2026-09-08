package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.actionlog.ActionLogCommand
import com.idrsys.ailis.base.application.dto.request.actionlog.ActionLogSearchParam
import com.idrsys.ailis.base.application.dto.response.ActionLogResponse
import com.idrsys.ailis.base.domain.model.ActionLog
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface ActionLogUseCase {
    suspend fun searchActionLogs(searchParam: ActionLogSearchParam, pageable: Pageable): Page<ActionLogResponse>
    suspend fun registerActionLog(command: ActionLogCommand): ActionLog
}
