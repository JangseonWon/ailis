package com.idrsys.ailis.base.shared.mapper

import com.idrsys.ailis.base.application.dto.response.HolyYearResponse
import com.idrsys.ailis.base.domain.model.HolyYear
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
interface HolyYearMapper {
    fun toResponse(model: HolyYear): HolyYearResponse
}
