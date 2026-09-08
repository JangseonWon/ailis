package com.idrsys.ailis.fotst.shared.mapper

import com.idrsys.ailis.fotst.application.dto.query.PatientDetail
import com.idrsys.ailis.fotst.application.dto.query.PatientDocumentStatusInfo
import com.idrsys.ailis.fotst.application.dto.query.PatientListInfo
import com.idrsys.ailis.fotst.application.dto.response.PatientDetailResponse
import com.idrsys.ailis.fotst.application.dto.response.PatientDocumentStatusResponse
import com.idrsys.ailis.fotst.application.dto.response.PatientListResponse
import org.mapstruct.Mapper
import org.mapstruct.ReportingPolicy

@Mapper(
    componentModel = "spring",
    unmappedTargetPolicy = ReportingPolicy.IGNORE
)
interface PatientMapper {
    fun toListResponse(patientListInfo: PatientListInfo): PatientListResponse
    fun toDetailResponse(patientDetail: PatientDetail): PatientDetailResponse
    fun toPatientDocumentStatusResponse(patientDocumentStatusInfo: PatientDocumentStatusInfo): PatientDocumentStatusResponse
}
