package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.request.notification.NotificationRegisterCommand
import com.idrsys.ailis.base.application.dto.request.notification.NotificationSearchParam
import com.idrsys.ailis.base.application.dto.request.notification.NotificationUpdateCommand
import com.idrsys.ailis.base.application.dto.request.user.UserUpdateCommand
import com.idrsys.ailis.base.application.dto.response.NotificationResponse
import com.idrsys.ailis.base.application.dto.response.UserResponse
import com.idrsys.ailis.base.application.usecase.NotificationUseCase
import com.idrsys.ailis.base.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "NotificationController", description = "사용자 Controller")
class NotificationController(
    private val notificationUseCase: NotificationUseCase
) {

    @GetMapping
    @Operation(summary = "notificationPage", description = "공지사항 목록 조회")
    suspend fun getUserList(
        @ParameterObject @Parameter(hidden = true) searchParam: NotificationSearchParam,
        @PageableDefault(page = 0, size = 20) pageable: Pageable
    ): Page<NotificationResponse> {
        return notificationUseCase.search(searchParam, pageable)
    }

    @GetMapping("/{notificationId}")
    @Operation(summary = "getNotification", description = "공지사항 상세 조회")
    suspend fun getUserList(
        @PathVariable notificationId: Long,
    ): NotificationResponse {
        return notificationUseCase.getById(notificationId)
    }


    @GetMapping("/popups")
    @Operation(summary = "popup notification", description = "공지사항 팝업 목록 조회")
    suspend fun getPopupNotifications(
        @ParameterObject @Parameter(hidden = true) searchParam: NotificationSearchParam,
    ): Flow<NotificationResponse> {
        return notificationUseCase.popups(searchParam)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "create notification", description = "공지사항 등록")
    suspend fun createNotification(
        @RequestBody cmd: NotificationRegisterCommand,
        @JwtAuthorization auth: AuthenticationAdmin
    ): NotificationResponse {
        return notificationUseCase.registerNotification(cmd, auth.adminId)
    }

    @PutMapping("/{notificationId}")
    @Operation(summary = "update notification", description = "공지사항 수정")
    suspend fun updateNotification(
        @PathVariable notificationId: Long,
        @RequestBody cmd: NotificationUpdateCommand,
        @JwtAuthorization auth: AuthenticationAdmin
    ): NotificationResponse {
        return notificationUseCase.update(notificationId, cmd, auth.adminId)
    }
    @DeleteMapping("/{notificationId}")
    @Operation(summary = "update notification", description = "공지사항 삭제")
    suspend fun deleteNotification(
        @PathVariable notificationId: Long,
        @JwtAuthorization auth: AuthenticationAdmin
    ) {
        return notificationUseCase.delete(notificationId, auth.adminId)
    }

}
