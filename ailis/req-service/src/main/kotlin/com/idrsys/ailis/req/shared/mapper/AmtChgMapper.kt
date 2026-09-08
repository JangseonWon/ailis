package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.application.dto.query.AmtChgInfo
import com.idrsys.ailis.req.application.dto.response.AmtChgListResponse
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import org.mapstruct.ReportingPolicy

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
interface AmtChgMapper {
    @Mappings(
        Mapping(target = "patientNm", source = "patientNm"),
        Mapping(target = "custNm", ignore = true),
        Mapping(target = "directCustNm", ignore = true),
        Mapping(target = "demandCharge", ignore = true),
        Mapping(target = "priceChangeNm", ignore = true),
        Mapping(target = "lastApprStatNm", ignore = true),
        Mapping(target = "apprLvlNm", ignore = true),
        Mapping(target = "creatorNm", ignore = true),
        Mapping(target = "currApproverNm", ignore = true),
        Mapping(target = "canApproveThisItem", ignore = true),
        Mapping(target = "canDeleteThisItem", ignore = true)
    )
    fun toListResponse(amtChgInfo: AmtChgInfo): AmtChgListResponse
}
