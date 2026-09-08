package com.idrsys.ailis.datacoll.application.service

import com.idrsys.ailis.datacoll.application.dto.LoginLogFailCommand
import com.idrsys.ailis.datacoll.application.dto.LoginLogSuccessCommand
import com.idrsys.ailis.datacoll.application.required.external.LoginLogPort
import com.idrsys.ailis.datacoll.application.usecase.LoginLogUseCase
import org.springframework.stereotype.Service

@Service
class LoginLogService(private val loginLogPort: LoginLogPort) : LoginLogUseCase {
    override suspend fun saveLoginLog(command: LoginLogSuccessCommand) {
        loginLogPort.saveLoginLog(command)
    }

    override suspend fun increaseFailureCount(command: LoginLogFailCommand) {
        loginLogPort.increaseFailureCount(command)
    }
}
