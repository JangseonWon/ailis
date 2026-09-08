package com.idrsys.ailis.base.application.required.repository

import com.idrsys.ailis.base.application.dto.request.actionlog.ActionLogSearchParam
import com.idrsys.ailis.base.application.dto.response.ActionLogResponse
import com.idrsys.ailis.base.domain.model.ActionLog
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface ActionLogCustomRepository {

    suspend fun save(actionLog: ActionLog): ActionLog

    suspend fun findBySearchParam(param: ActionLogSearchParam, pageable: Pageable): Page<ActionLogResponse>
}
