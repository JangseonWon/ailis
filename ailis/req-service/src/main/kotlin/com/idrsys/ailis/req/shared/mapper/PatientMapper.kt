package com.idrsys.ailis.req.shared.mapper

import com.idrsys.ailis.req.application.dto.query.PatientDetail
import com.idrsys.ailis.req.application.dto.query.PatientDocumentStatusInfo
import com.idrsys.ailis.req.application.dto.query.PatientListInfo
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.req.application.dto.response.PatientDetailResponse
import com.idrsys.ailis.req.application.dto.response.PatientDocumentStatusResponse
import com.idrsys.ailis.req.application.dto.response.PatientListResponse
import com.idrsys.ailis.req.domain.model.Patient
import org.mapstruct.Mapper
import org.mapstruct.Mapping
import org.mapstruct.Mappings
import org.mapstruct.ReportingPolicy
import java.time.LocalDateTime

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
interface PatientMapper {
    fun toListResponse(patientListInfo: PatientListInfo): PatientListResponse

    fun toDetailResponse(patientDetail: PatientDetail): PatientDetailResponse

    fun toPatientDocumentStatusResponse(patientDocumentStatusInfo: PatientDocumentStatusInfo): PatientDocumentStatusResponse

    @Mappings(
        Mapping(target = "patientId", ignore = true),
        Mapping(target = "tstReqStatCd", source = "command.tstReqStatCd"),
        Mapping(target = "useYn", constant = "true"),
        Mapping(target = "creator", source = "creator"),
        Mapping(target = "createDtime", source = "now"),
        Mapping(target = "updater", source = "creator"),
        Mapping(target = "updateDtime", source = "now")
    )
    fun toDomain(
        command: TstRequestSaveCommand,
        creator: String,
        now: LocalDateTime
    ): Patient
}