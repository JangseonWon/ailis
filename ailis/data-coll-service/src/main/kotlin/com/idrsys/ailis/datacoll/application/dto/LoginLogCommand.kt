package com.idrsys.ailis.datacoll.application.dto

import java.time.LocalDateTime

data class LoginLogSuccessCommand(
    val adminId: String,
    val accessIp: String,
    val loginDtime: LocalDateTime
)

data class LoginLogFailCommand(val adminId: String)
