package com.idrsys.ailis.base.application.dto.request.userNotification

data class UserNotificationSearchParam (
    val readYn: Boolean? = null,
    val creator: String? = null,
    val startDate: String? = null,
    val endDate: String? = null
)
