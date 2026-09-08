package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.userNotification.UserNotificationRegisterCommand
import com.idrsys.ailis.base.application.dto.request.userNotification.UserNotificationSearchParam
import com.idrsys.ailis.base.application.dto.response.UserNotificationResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface UserNotificationUseCase {
    suspend fun searchUserNotifications(searchParam: UserNotificationSearchParam, pageable: Pageable, userId: String): Page<UserNotificationResponse>

    suspend fun registerUserNotification(command: UserNotificationRegisterCommand, creator: String): UserNotificationResponse

    suspend fun markAsRead(userNtcnId: Long, userId: String): UserNotificationResponse

    suspend fun getUnreadCount(userId: String): Long

    suspend fun markAllAsRead(userId: String): Long
}
