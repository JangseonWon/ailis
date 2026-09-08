package com.idrsys.ailis.req.adapter.repository.patientHst

import com.idrsys.ailis.req.application.required.repository.patient.PatientHstRepository
import com.idrsys.ailis.req.domain.model.PatientHst
import kotlinx.coroutines.flow.collect
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface PatientHstDataRepository : CoroutineCrudRepository<PatientHst, String>

@Repository
class PatientHstRepositoryImpl(
    private val patientHstDataRepository: PatientHstDataRepository
) : PatientHstRepository {
    override suspend fun save(patientHst: PatientHst): PatientHst {
        return patientHstDataRepository.save(patientHst)
    }

    override suspend fun saveAll(patientHsts: List<PatientHst>) {
        patientHstDataRepository.saveAll(patientHsts).collect()
    }
}
