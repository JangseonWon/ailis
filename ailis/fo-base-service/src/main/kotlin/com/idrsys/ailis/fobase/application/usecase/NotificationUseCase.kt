package com.idrsys.ailis.fobase.application.usecase

import com.idrsys.ailis.fobase.application.dto.request.notification.NotificationSearchParam
import com.idrsys.ailis.fobase.application.dto.response.NotificationResponse
import com.idrsys.ailis.fobase.application.dto.response.NotificationSummaryResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface NotificationUseCase {
    suspend fun search(searchParam: NotificationSearchParam, frgnAcctYn: Boolean, isLoggedIn: Boolean, pageable: Pageable): Page<NotificationResponse>
    suspend fun popups(frgnAcctYn: Boolean, isLoggedIn: Boolean): List<NotificationResponse>
    suspend fun getById(notiId: Long, frgnAcctYn: Boolean, isLoggedIn: Boolean): NotificationResponse
    suspend fun getPrev(notiId: Long, frgnAcctYn: Boolean, isLoggedIn: Boolean): NotificationSummaryResponse?
    suspend fun getNext(notiId: Long, frgnAcctYn: Boolean, isLoggedIn: Boolean): NotificationSummaryResponse?
}
