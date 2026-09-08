package com.idrsys.ailis.base.application.dto.response

import java.time.LocalDateTime

data class UserNotificationResponse(
    val userNtcnId: Long,
    val userId: String,
    val ntcnType: String,
    val ntcnTitle: String,
    val ntcnCont: String,
    val linkType: String?,
    val readYn: Boolean,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime,
    val useYn: Boolean
)
