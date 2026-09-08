package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.notification.NotificationRegisterCommand
import com.idrsys.ailis.base.application.dto.request.notification.NotificationSearchParam
import com.idrsys.ailis.base.application.dto.request.notification.NotificationUpdateCommand
import com.idrsys.ailis.base.application.dto.response.NotificationResponse
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface NotificationUseCase {
    suspend fun getById(id: Long): NotificationResponse
    suspend fun search(searchParam: NotificationSearchParam, pageable: Pageable): Page<NotificationResponse>
    fun popups(searchParam: NotificationSearchParam): Flow<NotificationResponse>
    suspend fun registerNotification(command: NotificationRegisterCommand, creator: String): NotificationResponse
    suspend fun update(id: Long, command: NotificationUpdateCommand, updater: String): NotificationResponse
    suspend fun delete(id: Long, updater: String)

}
