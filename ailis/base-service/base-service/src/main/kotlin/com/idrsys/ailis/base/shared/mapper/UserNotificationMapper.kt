package com.idrsys.ailis.base.shared.mapper

import com.idrsys.ailis.base.application.dto.response.UserNotificationResponse
import com.idrsys.ailis.base.domain.model.UserNotification
import org.mapstruct.InjectionStrategy
import org.mapstruct.Mapper
import org.mapstruct.ReportingPolicy

@Mapper(
    componentModel = "spring",
    injectionStrategy = InjectionStrategy.CONSTRUCTOR,
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
interface UserNotificationMapper {
    fun toResponse(userNotification: UserNotification): UserNotificationResponse
}
