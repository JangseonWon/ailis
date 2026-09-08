package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.patient.PatientBatchLookupKey
import com.idrsys.ailis.req.application.dto.request.patient.PatientDocumentSearchParam
import com.idrsys.ailis.req.application.dto.request.patient.PatientHstSearchParam
import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.req.application.dto.request.patient.PatientUpdateCommand
import com.idrsys.ailis.req.application.dto.response.PatientBatchLookupResult
import com.idrsys.ailis.req.application.dto.response.PatientDetailResponse
import com.idrsys.ailis.req.application.dto.response.PatientDocumentStatusResponse
import com.idrsys.ailis.req.application.dto.response.PatientHstListResponse
import com.idrsys.ailis.req.application.dto.response.PatientListResponse
import com.idrsys.ailis.req.shared.vo.AuthenticationAdmin
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface PatientUseCase {
    suspend fun getPatientList(searchParam: PatientSearchParam, auth: AuthenticationAdmin): List<PatientListResponse>
    suspend fun getPatientPage(searchParam: PatientSearchParam, pageable: Pageable, auth: AuthenticationAdmin): Page<PatientListResponse>
    suspend fun getPatientDetail(patientId: String): PatientDetailResponse
    suspend fun updatePatient(patientId: String, command: PatientUpdateCommand, updater: String): String
    suspend fun updatePatientFileGroup(patientId: String, fileGroupId: String?, updater: String, reqRegYn: Boolean? = null, agmtRegYn: Boolean? = null): String
    suspend fun getPatientDocumentStatusPage(searchParam: PatientDocumentSearchParam, pageable: Pageable, auth: AuthenticationAdmin): Page<PatientDocumentStatusResponse>

    // Hst
    suspend fun getPatientHstPage(searchParam: PatientHstSearchParam, pageable: Pageable): Page<PatientHstListResponse>

    suspend fun batchLookupPatients(keys: List<PatientBatchLookupKey>): List<PatientBatchLookupResult>
}