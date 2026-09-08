package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.domain.model.TstTrn
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import org.mapstruct.ReportingPolicy
import java.time.LocalDate
import java.time.LocalDateTime

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.ERROR
)
interface TstTrnMapper {
    @Mappings(
        Mapping(target = "tstTrnId", ignore = true),
        Mapping(target = "tstReqDt", source = "tstReqDt"),
        Mapping(target = "tstReqNo", source = "tstReqNo"),
        Mapping(target = "tstReqStatCd", source = "tstReqStatCd"),
        Mapping(target = "patientHstId", source = "patientHstId"),
        Mapping(target = "creator", source = "creator"),
        Mapping(target = "createDtime", source = "now")
    )
    fun toDomain(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstReqStatCd: String,
        patientHstId: String,
        creator: String,
        now: LocalDateTime
    ): TstTrn
}
