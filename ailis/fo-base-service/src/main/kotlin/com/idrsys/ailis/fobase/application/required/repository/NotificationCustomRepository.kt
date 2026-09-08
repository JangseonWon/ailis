package com.idrsys.ailis.fobase.application.required.repository

import com.idrsys.ailis.fobase.application.dto.request.notification.NotificationSearchParam
import com.idrsys.ailis.fobase.domain.model.Notification
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Pageable

interface NotificationCustomRepository {
    suspend fun count(searchParam: NotificationSearchParam, notiTargetCds: List<String>): Long
    fun findAll(searchParam: NotificationSearchParam, notiTargetCds: List<String>, pageable: Pageable): Flow<Notification>
    suspend fun findPopups(notiTargetCds: List<String>): List<Notification>
    suspend fun findById(notiId: Long, notiTargetCds: List<String>): Notification?
    suspend fun findPrevById(notiId: Long, notiTargetCds: List<String>): Notification?
    suspend fun findNextById(notiId: Long, notiTargetCds: List<String>): Notification?
    suspend fun incrementReadCnt(notiId: Long)
}
