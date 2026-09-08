package com.idrsys.ailis.fotst.application.required.repository.patientHst

import com.idrsys.ailis.fotst.domain.model.PatientHst

interface PatientHstRepository {
    suspend fun save(patientHst: PatientHst): PatientHst
}
