package com.idrsys.ailis.base.application.dto.request.userNotification

data class UserNotificationRegisterCommand(
    val userId: String,
    val ntcnType: String,
    val ntcnTitle: String,
    val ntcnCont: String,
    val ntcnLink: String? = null,
    val useYn: Boolean = true
)
