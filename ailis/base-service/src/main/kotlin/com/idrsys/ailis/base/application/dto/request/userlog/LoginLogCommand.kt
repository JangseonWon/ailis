package com.idrsys.ailis.base.application.dto.request.userlog

import java.time.LocalDateTime

data class LoginLogCommand(
    val adminId: String,
    val accessIp: String,
    val loginDtime: LocalDateTime
)
