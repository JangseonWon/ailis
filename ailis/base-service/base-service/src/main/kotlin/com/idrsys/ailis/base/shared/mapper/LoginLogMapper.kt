package com.idrsys.ailis.base.shared.mapper

import com.idrsys.ailis.base.application.dto.response.LoginLogResponse
import com.idrsys.ailis.base.domain.model.LoginLog
import org.mapstruct.InjectionStrategy
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.ReportingPolicy

@Mapper(
    componentModel = "spring",
    injectionStrategy = InjectionStrategy.CONSTRUCTOR,
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
interface LoginLogMapper {
    @Mapping(source = "loginLogId", target = "loginLogId")
    fun toResponse(loginLog: LoginLog): LoginLogResponse
}
