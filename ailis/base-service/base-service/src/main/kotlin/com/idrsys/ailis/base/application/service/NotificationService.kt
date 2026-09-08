package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.notification.NotificationRegisterCommand
import com.idrsys.ailis.base.application.dto.request.notification.NotificationSearchParam
import com.idrsys.ailis.base.application.dto.request.notification.NotificationUpdateCommand
import com.idrsys.ailis.base.application.dto.response.NotificationResponse
import com.idrsys.ailis.base.application.required.repository.NoticeTargetCustomRepository
import com.idrsys.ailis.base.application.required.repository.NotificationCustomRepository
import com.idrsys.ailis.base.application.usecase.NotificationUseCase
import com.idrsys.ailis.base.domain.model.NoticeTarget
import com.idrsys.ailis.base.shared.exception.NotFoundException
import com.idrsys.ailis.base.shared.mapper.NotificationMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime
import java.util.UUID

@Service
@Transactional(readOnly = false)
class NotificationService(
    private val notificationRepository: NotificationCustomRepository,
    private val noticeTargetRepository: NoticeTargetCustomRepository,
    private val notificationMapper: NotificationMapper,
) : NotificationUseCase {
    @Transactional(readOnly = true)
    override suspend fun getById(id: Long): NotificationResponse {
        val notification = notificationRepository.findById(id)
            ?: throw NotFoundException("공지사항을 찾을 수 없습니다: $id")
        val targetCds = noticeTargetRepository.findByNotiId(id)
            .map { it.notiTargetCd }
            .toList()
        return notificationMapper.toResponse(notification).copy(notiTargetCds = targetCds)
    }

    @Transactional(readOnly = true)
    override suspend fun search(searchParam: NotificationSearchParam, pageable: Pageable): Page<NotificationResponse> {
        val total = notificationRepository.countNotifications(searchParam)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        val users = notificationRepository.findNotifications(searchParam, pageable).toList()
        val responses = users.map(notificationMapper::toResponse)

        return PageImpl(responses, pageable, total)
    }

    @Transactional(readOnly = true)
    override fun popups(searchParam: NotificationSearchParam): Flow<NotificationResponse> {
        return notificationRepository.findNotifications(searchParam, Pageable.unpaged())
            .map(notificationMapper::toResponse)
    }

    override suspend fun registerNotification(command: NotificationRegisterCommand, creator: String): NotificationResponse {
        val now = LocalDateTime.now()

        val newNotification = notificationMapper.toDomain(command, creator, now)
        val regiNotification = notificationRepository.save(newNotification)

        command.notiTargetCds.forEach { targetCd ->
            val target = NoticeTarget(
                notiTargetId = UUID.randomUUID().toString(),
                notiId = regiNotification.notiId!!,
                notiTargetCd = targetCd,
                creator = creator,
                createDtime = now,
                updater = creator,
                updateDtime = now
            )
            noticeTargetRepository.save(target)
        }

        return notificationMapper.toResponse(regiNotification).copy(notiTargetCds = command.notiTargetCds)
    }

    override suspend fun update(id: Long, command: NotificationUpdateCommand, updater: String): NotificationResponse {
        val current = notificationRepository.findById(id)
            ?: throw NotFoundException("공지사항을 찾을 수 없습니다: $id")

        current.update(command, updater)
        val saved = notificationRepository.save(current)

        noticeTargetRepository.deleteByNotiId(id)
        val now = LocalDateTime.now()
        command.notiTargetCds.forEach { targetCd ->
            val target = NoticeTarget(
                notiTargetId = UUID.randomUUID().toString(),
                notiId = id,
                notiTargetCd = targetCd,
                creator = updater,
                createDtime = now,
                updater = updater,
                updateDtime = now
            )
            noticeTargetRepository.save(target)
        }

        return notificationMapper.toResponse(saved).copy(notiTargetCds = command.notiTargetCds)
    }

    override suspend fun delete(id: Long, updater: String) {
        val current = notificationRepository.findById(id)
            ?: throw NotFoundException("공지사항을 찾을 수 없습니다: $id")

        current.delete(updater)

        notificationRepository.save(current) // useYn=false 반영
    }
}
