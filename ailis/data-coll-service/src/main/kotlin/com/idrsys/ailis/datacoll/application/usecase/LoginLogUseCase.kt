package com.idrsys.ailis.datacoll.application.usecase

import com.idrsys.ailis.datacoll.application.dto.LoginLogFailCommand
import com.idrsys.ailis.datacoll.application.dto.LoginLogSuccessCommand

interface LoginLogUseCase {
    suspend fun saveLoginLog(command: LoginLogSuccessCommand)
    suspend fun increaseFailureCount(command: LoginLogFailCommand)
}
