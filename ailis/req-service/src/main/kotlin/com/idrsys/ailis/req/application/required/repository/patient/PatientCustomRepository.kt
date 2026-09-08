package com.idrsys.ailis.req.application.required.repository.patient

import com.idrsys.ailis.req.application.dto.query.PatientDetail
import com.idrsys.ailis.req.application.dto.query.PatientDocumentStatusInfo
import com.idrsys.ailis.req.application.dto.query.PatientInfo
import com.idrsys.ailis.req.application.dto.query.PatientListInfo
import com.idrsys.ailis.req.application.dto.query.TestRequestExcelInfo
import com.idrsys.ailis.req.application.dto.request.patient.PatientDocumentSearchParam
import com.idrsys.ailis.req.application.dto.request.patient.PatientSearchParam
import com.idrsys.ailis.req.domain.model.Patient
import org.springframework.data.domain.Pageable
import java.time.LocalDate

interface PatientCustomRepository {
    suspend fun countPatients(searchParam: PatientSearchParam): Long
    suspend fun countPatientDocumentStatus(searchParam: PatientDocumentSearchParam): Long
    suspend fun findPatients(searchParam: PatientSearchParam, pageable: Pageable = Pageable.unpaged()): List<PatientListInfo>
    suspend fun findPatientDocumentStatus(searchParam: PatientDocumentSearchParam, pageable: Pageable= Pageable.unpaged()): List<PatientDocumentStatusInfo>
    suspend fun findPatientByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): PatientInfo?
    suspend fun findPatientsByTstReqDtAndTstReqNoPairs(pairs: List<Pair<LocalDate, Long>>): List<PatientInfo>
    suspend fun findPatientDetailById(id: String): PatientDetail?
    suspend fun findPatientEntityByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Patient?
    suspend fun existByRequestCd(reqDt: LocalDate, reqNo: Long): Boolean
    suspend fun findPatientsByIds(ids: List<String>): List<PatientInfo>
    suspend fun findSpecimenNamesByPatientIds(ids: List<String>): Map<String, String>
    suspend fun findPatientsWithTstItems(searchParam: PatientSearchParam): List<TestRequestExcelInfo>
}