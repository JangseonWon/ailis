package com.idrsys.ailis.req.application.required.repository.patient

import com.idrsys.ailis.req.domain.model.Patient

interface PatientRepository {
    suspend fun save(patient: Patient): Patient
    suspend fun findById(id: String): Patient?
    suspend fun deleteById(id: String)
}
