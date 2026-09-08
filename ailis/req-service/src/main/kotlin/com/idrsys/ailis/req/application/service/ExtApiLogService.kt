package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.extApiLog.ExtApiLogSaveCommand
import com.idrsys.ailis.req.application.required.repository.extApiLog.ExtApiLogRepository
import com.idrsys.ailis.req.application.usecase.ExtApiLogInnerUseCase
import org.springframework.stereotype.Service

@Service
class ExtApiLogService(
    private val extApiLogRepository: ExtApiLogRepository
) : ExtApiLogInnerUseCase {

    override suspend fun save(command: ExtApiLogSaveCommand) {
        extApiLogRepository.insert(command)
    }
}
