package com.idrsys.ailis.fobase.shared.mapper

import com.idrsys.ailis.fobase.application.dto.request.system.SysCodeRegisterCommand
import com.idrsys.ailis.fobase.application.dto.response.SysCodeResponse
import com.idrsys.ailis.fobase.domain.model.SysCode
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import java.time.LocalDateTime

@Mapper(componentModel = "spring")
interface SystemCodeMapper {
    fun toResponse(sysCode: SysCode): SysCodeResponse

    @Mappings(
        Mapping(target = "creator", source = "creator"),
        Mapping(target = "createDtime", source = "crDtime"),
        Mapping(target = "updater", source = "creator"),
        Mapping(target = "updateDtime", source = "crDtime")
    )
    fun toDomain(cmd: SysCodeRegisterCommand, creator: String, crDtime: LocalDateTime): SysCode
}