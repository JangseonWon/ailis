package com.idrsys.ailis.base.shared.mapper

import com.idrsys.ailis.base.application.dto.request.bzstnd.BzStndCodeRegisterCommand
import com.idrsys.ailis.base.application.dto.response.BzStndCodeResponse
import com.idrsys.ailis.base.domain.model.BzStndCode
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import java.time.LocalDateTime

@Mapper(componentModel = "spring")
interface BzStndCodeMapper {

    fun toResponse(bzStndCode: BzStndCode): BzStndCodeResponse

    @Mapping(target = "creator",     source = "creator")
    @Mapping(target = "updater",     source = "creator")
    @Mapping(target = "createDtime", source = "now")
    @Mapping(target = "updateDtime", source = "now")
    fun toDomain(cmd: BzStndCodeRegisterCommand, creator: String, now: LocalDateTime): BzStndCode

}