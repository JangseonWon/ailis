package com.idrsys.ailis.fotst.application.required.repository.patient

import com.idrsys.ailis.fotst.application.dto.query.PatientDetail
import com.idrsys.ailis.fotst.application.dto.query.PatientDocumentStatusInfo
import com.idrsys.ailis.fotst.application.dto.query.PatientListInfo
import com.idrsys.ailis.fotst.application.dto.request.patient.PatientDocumentSearchParam
import com.idrsys.ailis.fotst.application.dto.request.patient.PatientSearchParam
import org.springframework.data.domain.Pageable

interface PatientCustomRepository {
    suspend fun countPatients(searchParam: PatientSearchParam): Long
    suspend fun countPatientDocumentStatus(searchParam: PatientDocumentSearchParam): Long
    suspend fun findPatients(searchParam: PatientSearchParam, pageable: Pageable = Pageable.unpaged()): List<PatientListInfo>
    suspend fun findPatientDocumentStatus(searchParam: PatientDocumentSearchParam, pageable: Pageable = Pageable.unpaged()): List<PatientDocumentStatusInfo>
    suspend fun findPatientDetailById(id: String): PatientDetail?
}
