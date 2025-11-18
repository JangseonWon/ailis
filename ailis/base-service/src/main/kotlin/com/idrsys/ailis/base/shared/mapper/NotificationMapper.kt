package com.idrsys.ailis.base.shared.mapper

import com.idrsys.ailis.base.application.dto.request.notification.NotificationRegisterCommand
import com.idrsys.ailis.base.application.dto.response.NotificationResponse
import com.idrsys.ailis.base.domain.model.Notification
import org.mapstruct.*
import java.time.LocalDateTime

@Mapper(componentModel = "spring")
interface NotificationMapper {
    fun toResponse(model: Notification): NotificationResponse

    fun toResponse(models: List<Notification>): List<NotificationResponse>

    @Mapping(target = "creator",     source = "creator")
    @Mapping(target = "updater",     source = "creator")
    @Mapping(target = "createDtime", source = "crDtime")
    @Mapping(target = "updateDtime", source = "crDtime")
    fun toDomain(command: NotificationRegisterCommand, creator: String, crDtime: LocalDateTime): Notification
}