package com.idrsys.ailis.base.application.required.repository

import com.idrsys.ailis.base.application.dto.request.userNotification.UserNotificationSearchParam
import com.idrsys.ailis.base.domain.model.UserNotification
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface UserNotificationCustomRepository {

    suspend fun save(userNotification: UserNotification): UserNotification

    suspend fun findById(userNtcnId: Long): UserNotification?

    suspend fun findBySearchParam(param: UserNotificationSearchParam, pageable: Pageable, userId: String): Page<UserNotification>

    suspend fun countUnread(userId: String): Long

    suspend fun markAsRead(userNtcnId: Long, userId: String): UserNotification?

    suspend fun markAllAsRead(userId: String): Long
}
