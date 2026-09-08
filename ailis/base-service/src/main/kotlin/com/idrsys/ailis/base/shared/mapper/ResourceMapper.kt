package com.idrsys.ailis.base.shared.mapper

import com.idrsys.ailis.base.application.dto.request.ResourceCreateCommand
import com.idrsys.ailis.base.application.dto.request.ResourceUpdateCommand
import com.idrsys.ailis.base.application.dto.response.ResourceResponse
import com.idrsys.ailis.base.domain.model.Resource
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import java.time.LocalDateTime

@Mapper(componentModel = "spring")
interface ResourceMapper {

    @Mappings(
        Mapping(target = "resourceId", ignore = true),
        Mapping(target = "creator", source = "creator"),
        Mapping(target = "createDtime", source = "crDtime"),
        Mapping(target = "updater", source = "creator"),
        Mapping(target = "updateDtime", source = "crDtime"),
        Mapping(target = "useYn", constant = "true")
    )
    fun toDomain(command: ResourceCreateCommand, creator: String, crDtime: LocalDateTime): Resource
    fun toResponse(model: Resource): ResourceResponse
}
