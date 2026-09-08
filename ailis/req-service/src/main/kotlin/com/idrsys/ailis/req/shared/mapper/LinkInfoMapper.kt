package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.application.dto.query.LinkInfoListInfo
import com.idrsys.ailis.req.application.dto.response.LinkInfoListResponse
import org.mapstruct.Mapper

@Mapper(componentModel = "spring")
interface LinkInfoMapper {
    fun toListResponse(info: LinkInfoListInfo): LinkInfoListResponse
}
