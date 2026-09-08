package com.idrsys.ailis.datacoll.application.required.external

import com.idrsys.ailis.datacoll.application.dto.LoginLogFailCommand
import com.idrsys.ailis.datacoll.application.dto.LoginLogSuccessCommand

interface LoginLogPort {
    suspend fun saveLoginLog(command: LoginLogSuccessCommand)
    suspend fun increaseFailureCount(command: LoginLogFailCommand)
}
