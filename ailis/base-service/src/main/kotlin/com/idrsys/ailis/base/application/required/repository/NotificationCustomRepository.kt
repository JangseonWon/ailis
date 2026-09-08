package com.idrsys.ailis.base.application.required.repository

import com.idrsys.ailis.base.application.dto.request.notification.NotificationSearchParam
import com.idrsys.ailis.base.domain.model.Notification
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Pageable

interface NotificationCustomRepository {

    suspend fun save(notification: Notification): Notification

    suspend fun findById(id: Long): Notification?

    suspend fun countNotifications(searchParam: NotificationSearchParam): Long

    fun findNotifications(searchParam: NotificationSearchParam, pageable: Pageable): Flow<Notification>
}

