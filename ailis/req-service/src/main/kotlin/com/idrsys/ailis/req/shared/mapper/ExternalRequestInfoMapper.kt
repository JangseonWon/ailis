package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.application.dto.query.ExternalRequestListInfo
import com.idrsys.ailis.req.application.dto.response.ExternalRequestResponse
import com.idrsys.ailis.req.domain.model.ExternalRequestInfo
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings

@Mapper(componentModel = "spring")
abstract class ExternalRequestInfoMapper {
    abstract fun toListResponse(info: ExternalRequestListInfo): ExternalRequestResponse

    @Mappings(
        Mapping(target = "rgstNm", ignore = true),
        Mapping(target = "patGenderNm", ignore = true),
        Mapping(target = "rawRequest", ignore = true),
    )
    abstract fun toInfoResponse(info: ExternalRequestInfo): ExternalRequestResponse
}
