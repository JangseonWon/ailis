package com.idrsys.ailis.req.application.required.repository.patient

import com.idrsys.ailis.req.domain.model.PatientHst

interface PatientHstRepository {
    suspend fun save(patientHst: PatientHst): PatientHst
    suspend fun saveAll(patientHsts: List<PatientHst>)
}