package com.idrsys.ailis.base.shared.mapper

import com.idrsys.ailis.base.application.dto.request.batchjob.BatchJobInfoCreateCommand
import com.idrsys.ailis.base.application.dto.response.BatchJobInfoResponse
import com.idrsys.ailis.base.domain.model.BatchJobInfo
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import java.time.LocalDateTime

@Mapper(componentModel = "spring")
interface BatchJobInfoMapper {

    @Mappings(
        Mapping(target = "creator", source = "creator"),
        Mapping(target = "createDtime", source = "crDtime"),
        Mapping(target = "updater", source = "creator"),
        Mapping(target = "updateDtime", source = "crDtime"),
        Mapping(target = "useYn", constant = "true")
    )
    fun toDomain(command: BatchJobInfoCreateCommand, creator: String, crDtime: LocalDateTime): BatchJobInfo

    fun toResponse(batchJobInfo: BatchJobInfo): BatchJobInfoResponse
}
