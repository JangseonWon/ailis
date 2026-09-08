package com.idrsys.ailis.base.shared.mapper

import com.idrsys.ailis.base.application.dto.response.ActionLogResponse
import com.idrsys.ailis.base.domain.model.ActionLog
import org.mapstruct.InjectionStrategy
import org.mapstruct.Mapper
import org.mapstruct.ReportingPolicy

@Mapper(
    componentModel = "spring",
    injectionStrategy = InjectionStrategy.CONSTRUCTOR,
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
interface ActionLogMapper {
    fun toResponse(actionLog: ActionLog): ActionLogResponse
}
