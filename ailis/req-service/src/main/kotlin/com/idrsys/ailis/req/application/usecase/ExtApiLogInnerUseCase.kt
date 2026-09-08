package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.extApiLog.ExtApiLogSaveCommand

interface ExtApiLogInnerUseCase {
    suspend fun save(command: ExtApiLogSaveCommand)
}
