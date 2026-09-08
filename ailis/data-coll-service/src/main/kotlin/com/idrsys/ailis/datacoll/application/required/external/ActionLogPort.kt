package com.idrsys.ailis.datacoll.application.required.external

import com.idrsys.ailis.datacoll.application.dto.ActionLogDto

interface ActionLogPort {
    suspend fun save(actionLog: ActionLogDto)
}
