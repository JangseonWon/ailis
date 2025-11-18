package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.request.userNotification.UserNotificationRegisterCommand
import com.idrsys.ailis.base.application.dto.request.userNotification.UserNotificationSearchParam
import com.idrsys.ailis.base.application.dto.response.UserNotificationResponse
import com.idrsys.ailis.base.application.usecase.UserNotificationUseCase
import com.idrsys.ailis.base.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/users/ntcn")
@Tag(name = "NotificationController", description = "알림 Controller")
class UserNotificationController(
    private val userNotificationUseCase: UserNotificationUseCase
) {
    @GetMapping
    @Operation(summary = "notification Page", description = "알림 목록 조회")
    suspend fun getUserNotificationList(
        @ParameterObject param: UserNotificationSearchParam,
        @PageableDefault(page = 0, size = 15) pageable: Pageable,
        @JwtAuthorization auth: AuthenticationAdmin // Add auth parameter
    ): Page<UserNotificationResponse> {
        return userNotificationUseCase.searchUserNotifications(param, pageable, auth.adminId)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "registerNotification", description = "알림 등록")
    suspend fun registerUserNotification(
        @RequestBody command: UserNotificationRegisterCommand, @JwtAuthorization auth: AuthenticationAdmin
    ): UserNotificationResponse {
        return userNotificationUseCase.registerUserNotification(command, auth.adminId)
    }

    @PutMapping("/{userNtcnId}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "markAsRead", description = "알림 읽음 처리")
    suspend fun markAsRead(
        @PathVariable userNtcnId: Long,
        @JwtAuthorization auth: AuthenticationAdmin
    ): UserNotificationResponse {
        return userNotificationUseCase.markAsRead(userNtcnId, auth.adminId)
    }

    @PutMapping // New endpoint for marking all as read
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "markAllAsRead", description = "모든 알림 읽음 처리")
    suspend fun markAllAsRead(
        @JwtAuthorization auth: AuthenticationAdmin
    ): Long {
        return userNotificationUseCase.markAllAsRead(auth.adminId)
    }

    @GetMapping("/unread-count")
    @Operation(summary = "getUnreadCount", description = "읽지 않은 알림 수 조회")
    suspend fun getUnreadCount(
        @JwtAuthorization auth: AuthenticationAdmin
    ): Long {
        return userNotificationUseCase.getUnreadCount(auth.adminId)
    }
}
