package com.idrsys.ailis.fobase.shared.mapper

import com.idrsys.ailis.fobase.application.dto.request.category.CateCodeRegisterCommand
import com.idrsys.ailis.fobase.application.dto.response.CateCodeResponse
import com.idrsys.ailis.fobase.domain.model.CateCode
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import java.time.LocalDateTime

@Mapper(componentModel = "spring")
interface CateCodeMapper {

    fun toResponse(cateCode: CateCode): CateCodeResponse

    @Mappings(
        Mapping(target = "creator", source = "creator"),
        Mapping(target = "createDtime", source = "crDtime"),
        Mapping(target = "updater", source = "creator"),
        Mapping(target = "updateDtime", source = "crDtime")
    )
    fun toDomain(cmd: CateCodeRegisterCommand, creator: String, crDtime: LocalDateTime): CateCode
}