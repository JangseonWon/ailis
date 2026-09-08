package com.idrsys.ailis.fotst.application.required.repository.patient

import com.idrsys.ailis.fotst.domain.model.Patient
import java.time.LocalDate

interface PatientRepository {
    suspend fun save(patient: Patient): Patient
    suspend fun findById(id: String): Patient?
    suspend fun findByRequest(tstReqDt: LocalDate, tstReqNo: Long): Patient?
    suspend fun deleteById(id: String)
}
