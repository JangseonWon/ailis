package com.idrsys.ailis.base.shared.mapper

import com.idrsys.ailis.base.application.dto.response.HolyStndResponse
import com.idrsys.ailis.base.domain.model.HolyStnd
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
interface HolyStndMapper {
    fun toResponse(model: HolyStnd): HolyStndResponse
}
