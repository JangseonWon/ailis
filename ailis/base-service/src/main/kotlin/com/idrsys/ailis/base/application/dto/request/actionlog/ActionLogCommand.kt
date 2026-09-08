package com.idrsys.ailis.base.application.dto.request.actionlog

import java.time.LocalDateTime

data class ActionLogCommand(
    val pageUrl: String,
    val requestUrl: String,
    val apiMethod: String,
    val reqParam: String?,
    val accessIpAddr: String?,
    val timestamp: LocalDateTime,
    val reqUser: String
)