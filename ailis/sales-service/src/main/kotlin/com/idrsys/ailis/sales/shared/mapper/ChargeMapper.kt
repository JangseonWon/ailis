package com.idrsys.ailis.sales.shared.mapper

import com.idrsys.ailis.sales.application.dto.query.ChargeWithDetails
import com.idrsys.ailis.sales.application.dto.response.ChargeResponse
import com.idrsys.ailis.sales.domain.model.Charge
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings

@Mapper(componentModel = "spring")
interface ChargeMapper {
    fun toResponse(dto: ChargeWithDetails): ChargeResponse

    @Mappings(
        Mapping(target = "custNm", ignore = true),
        Mapping(target = "bzoffiCd", ignore = true),
        Mapping(target = "bzoffiNm", ignore = true)
    )
    fun toResponse(charge: Charge): ChargeResponse
}
