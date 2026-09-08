package com.idrsys.ailis.datacoll.application.usecase

import com.idrsys.ailis.datacoll.application.dto.ActionLogDto

interface ActionLogUseCase {
    suspend fun saveActionLog(actionLog: ActionLogDto)
}
