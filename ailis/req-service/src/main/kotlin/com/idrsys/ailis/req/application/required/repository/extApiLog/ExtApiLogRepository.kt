package com.idrsys.ailis.req.application.required.repository.extApiLog

import com.idrsys.ailis.req.application.dto.request.extApiLog.ExtApiLogSaveCommand

interface ExtApiLogRepository {
    suspend fun insert(command: ExtApiLogSaveCommand)
}
