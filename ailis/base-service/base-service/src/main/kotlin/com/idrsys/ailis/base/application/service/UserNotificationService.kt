package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.userNotification.UserNotificationRegisterCommand
import com.idrsys.ailis.base.application.dto.request.userNotification.UserNotificationSearchParam
import com.idrsys.ailis.base.application.dto.response.UserNotificationResponse
import com.idrsys.ailis.base.application.required.repository.UserNotificationCustomRepository
import com.idrsys.ailis.base.application.usecase.UserNotificationUseCase
import com.idrsys.ailis.base.domain.model.UserNotification
import com.idrsys.ailis.base.shared.exception.NotFoundException
import com.idrsys.ailis.base.shared.mapper.UserNotificationMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = false)
class UserNotificationService(
    private val userNotificationRepository: UserNotificationCustomRepository,
    private val userNotificationMapper: UserNotificationMapper
) : UserNotificationUseCase {
    @Transactional(readOnly = true)
    override suspend fun searchUserNotifications(searchParam: UserNotificationSearchParam, pageable: Pageable, userId: String): Page<UserNotificationResponse> {
        return userNotificationRepository.findBySearchParam(searchParam, pageable, userId).map { userNotification ->
            userNotificationMapper.toResponse(userNotification)
        }
    }

    override suspend fun registerUserNotification(command: UserNotificationRegisterCommand, creator: String): UserNotificationResponse {
        val now = LocalDateTime.now()

        val newNotification = UserNotification(
            userNtcnId = 0L,
            userId = command.userId,
            ntcnType = command.ntcnType,
            ntcnTitle = command.ntcnTitle,
            ntcnCont = command.ntcnCont,
            ntcnLink = command.ntcnLink,
            readYn = false,
            creator = creator,
            createDtime = now,
            updater = creator,
            updateDtime = now,
            useYn = command.useYn
        ).apply { setAsNew() }

        val userNotification = userNotificationRepository.save(newNotification)

        return userNotificationMapper.toResponse(userNotification)
    }

    override suspend fun markAsRead(userNtcnId: Long, userId: String): UserNotificationResponse {
        val userNotification = userNotificationRepository.markAsRead(userNtcnId, userId) ?: throw NotFoundException(userNtcnId.toString())
        return userNotificationMapper.toResponse(userNotification)
    }

    @Transactional(readOnly = true)
    override suspend fun getUnreadCount(userId: String): Long {
        return userNotificationRepository.countUnread(userId)
    }

    override suspend fun markAllAsRead(userId: String): Long {
        return userNotificationRepository.markAllAsRead(userId)
    }
}
