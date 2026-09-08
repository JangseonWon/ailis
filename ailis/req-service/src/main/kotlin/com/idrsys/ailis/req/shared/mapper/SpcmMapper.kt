package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.application.dto.request.tstRequest.SpcmSaveCommand
import com.idrsys.ailis.req.domain.model.Spcm
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import org.mapstruct.ReportingPolicy
import java.time.LocalDate
import java.time.LocalDateTime

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
interface SpcmMapper {
    @Mappings(
        Mapping(target = "spcmId", ignore = true),
        Mapping(target = "tstReqDt", source = "tstReqDt"),
        Mapping(target = "tstReqNo", source = "tstReqNo"),
        Mapping(target = "spcmNo", source = "command.spcmNo"),
        Mapping(target = "parentTstReqSpcmId", constant = "null"),
        Mapping(target = "spcmCd", source = "command.spcmCd"),
        Mapping(target = "spcmStatCd", source = "command.spcmStatCd"),
        Mapping(target = "spcmMemo", source = "command.spcmMemo"),
        Mapping(target = "spcmTakeDt", source = "command.spcmTakeDt"),
        Mapping(target = "spcmStrgDtime", source = "command.spcmStrgDtime"),
        Mapping(target = "removeYn", source = "command.removeYn"),
        Mapping(target = "rackCd", ignore = true),
        Mapping(target = "rackPositRow", ignore = true),
        Mapping(target = "rackPositCol", ignore = true),
        Mapping(target = "creator", source = "creator"),
        Mapping(target = "createDtime", source = "now"),
        Mapping(target = "updater", source = "creator"),
        Mapping(target = "updateDtime", source = "now")
    )
    fun toDomain(
        command: SpcmSaveCommand,
        tstReqDt: LocalDate,
        tstReqNo: Long,
        creator: String,
        now: LocalDateTime
    ): Spcm
}
