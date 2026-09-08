package com.idrsys.ailis.base.application.dto.response

import java.time.LocalDateTime

data class LoginLogResponse(
    val loginLogId: Long?,
    val userId: String,
    val deptNm: String?,
    val userNm: String?,
    val accessIpAddr: String?,
    val macAddr: String?,
    val loginDtime: LocalDateTime?,
    val logoutDtime: LocalDateTime?,
    val creator: String?,
    val createDtime: LocalDateTime?,
    val updater: String?,
    val updateDtime: LocalDateTime?,
    val position: String?,
    val loginCount: Long
)