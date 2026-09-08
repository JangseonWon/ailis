package com.idrsys.ailis.fobase.adapter.web

import com.idrsys.ailis.fobase.application.dto.request.notification.NotificationSearchParam
import com.idrsys.ailis.fobase.application.dto.response.NotificationResponse
import com.idrsys.ailis.fobase.application.dto.response.NotificationSummaryResponse
import com.idrsys.ailis.fobase.application.usecase.NotificationUseCase
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/fo/notifications")
@Tag(name = "NotificationController", description = "FO 공지사항 Controller")
class NotificationController(
    private val notificationUseCase: NotificationUseCase,
) {
    @GetMapping
    suspend fun getNotifications(
        @ParameterObject @Parameter(hidden = true) searchParam: NotificationSearchParam,
        @PageableDefault(size = 20) pageable: Pageable,
        @RequestHeader("X-Auth-FrgnAcctYn", defaultValue = "false") frgnAcctYn: Boolean,
        @RequestHeader("X-Auth-UserId", required = false) userId: String?,
    ): Page<NotificationResponse> {
        return notificationUseCase.search(searchParam, frgnAcctYn, isLoggedIn(userId), pageable)
    }

    @GetMapping("/popups")
    @Parameter(description = "로그인 화면(비로그인)/로그인 직후 팝업 공지 목록. X-Auth-UserId 헤더 유무로 로그인 여부를 판단한다(게이트웨이가 인증된 요청에만 주입).")
    suspend fun getPopupNotifications(
        @RequestHeader("X-Auth-FrgnAcctYn", defaultValue = "false") frgnAcctYn: Boolean,
        @RequestHeader("X-Auth-UserId", required = false) userId: String?,
    ): List<NotificationResponse> {
        return notificationUseCase.popups(frgnAcctYn, isLoggedIn(userId))
    }

    @GetMapping("/{notiId}")
    suspend fun getNotification(
        @PathVariable notiId: Long,
        @RequestHeader("X-Auth-FrgnAcctYn", defaultValue = "false") frgnAcctYn: Boolean,
        @RequestHeader("X-Auth-UserId", required = false) userId: String?,
    ): NotificationResponse {
        return notificationUseCase.getById(notiId, frgnAcctYn, isLoggedIn(userId))
    }

    @GetMapping("/{notiId}/prev")
    suspend fun getPrevNotification(
        @PathVariable notiId: Long,
        @RequestHeader("X-Auth-FrgnAcctYn", defaultValue = "false") frgnAcctYn: Boolean,
        @RequestHeader("X-Auth-UserId", required = false) userId: String?,
    ): NotificationSummaryResponse? {
        return notificationUseCase.getPrev(notiId, frgnAcctYn, isLoggedIn(userId))
    }

    @GetMapping("/{notiId}/next")
    suspend fun getNextNotification(
        @PathVariable notiId: Long,
        @RequestHeader("X-Auth-FrgnAcctYn", defaultValue = "false") frgnAcctYn: Boolean,
        @RequestHeader("X-Auth-UserId", required = false) userId: String?,
    ): NotificationSummaryResponse? {
        return notificationUseCase.getNext(notiId, frgnAcctYn, isLoggedIn(userId))
    }

    private fun isLoggedIn(userId: String?) = !userId.isNullOrBlank()
}
