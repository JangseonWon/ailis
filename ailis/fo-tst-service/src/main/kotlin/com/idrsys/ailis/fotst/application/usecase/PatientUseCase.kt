package com.idrsys.ailis.fotst.application.usecase

import com.idrsys.ailis.fotst.application.dto.request.patient.PatientDocumentSearchParam
import com.idrsys.ailis.fotst.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.fotst.application.dto.request.patient.PatientUpdateCommand
import com.idrsys.ailis.fotst.application.dto.response.PatientDetailResponse
import com.idrsys.ailis.fotst.application.dto.response.PatientDocumentStatusResponse
import com.idrsys.ailis.fotst.application.dto.response.PatientListResponse
import com.idrsys.ailis.fotst.shared.vo.AuthenticationAdmin
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface PatientUseCase {
    suspend fun getPatientList(searchParam: PatientSearchParam, auth: AuthenticationAdmin): List<PatientListResponse>
    suspend fun getPatientPage(searchParam: PatientSearchParam, pageable: Pageable, auth: AuthenticationAdmin): Page<PatientListResponse>
    suspend fun getPatientDetail(patientId: String): PatientDetailResponse
    suspend fun updatePatient(patientId: String, command: PatientUpdateCommand, updater: String): String
    suspend fun updatePatientFileGroup(patientId: String, fileGroupId: String?, updater: String): String
    suspend fun getPatientDocumentStatusPage(searchParam: PatientDocumentSearchParam, pageable: Pageable, auth: AuthenticationAdmin): Page<PatientDocumentStatusResponse>
}
