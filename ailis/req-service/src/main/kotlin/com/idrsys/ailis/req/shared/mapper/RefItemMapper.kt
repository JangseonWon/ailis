package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.application.dto.query.RefItemInfo
import com.idrsys.ailis.req.application.dto.request.tstRequest.RefItemSaveCommand
import com.idrsys.ailis.req.application.dto.response.RefItemResponse
import com.idrsys.ailis.req.domain.model.RefItem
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
interface RefItemMapper {
    @Mapping(target = "refNm", source = "refNm")
    fun toResponse(refItemInfo: RefItemInfo): RefItemResponse

    @Mappings(
        Mapping(target = "refItemId", ignore = true),
        Mapping(target = "tstReqDt", source = "tstReqDt"),
        Mapping(target = "tstReqNo", source = "tstReqNo"),
        Mapping(target = "refCd", source = "command.refCd"),
        Mapping(target = "refCont", source = "command.refCont"),
        Mapping(target = "creator", source = "creator"),
        Mapping(target = "createDtime", source = "now"),
        Mapping(target = "updater", source = "creator"),
        Mapping(target = "updateDtime", source = "now")
    )
    fun toDomain(
        command: RefItemSaveCommand,
        tstReqDt: LocalDate,
        tstReqNo: Long,
        creator: String,
        now: LocalDateTime
    ): RefItem
}
