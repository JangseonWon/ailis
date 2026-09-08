package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.application.dto.query.PatientInfo
import com.idrsys.ailis.req.application.dto.response.TstRequestDetailResponse
import org.mapstruct.Mapper
import org.mapstruct.ReportingPolicy

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
interface TstRequestMapper {
    fun toDetailResponse(patientInfo: PatientInfo): TstRequestDetailResponse
}