package com.idrsys.ailis.req.adapter.repository.patient

import com.idrsys.ailis.req.application.required.repository.patient.PatientRepository
import com.idrsys.ailis.req.domain.model.Patient
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface PatientDataRepository : CoroutineCrudRepository<Patient, String>

@Repository
class PatientRepositoryImpl(
    private val patientDataRepository: PatientDataRepository
) : PatientRepository {
    override suspend fun save(patient: Patient): Patient {
        return patientDataRepository.save(patient)
    }
    override suspend fun findById(id: String): Patient? {
        return patientDataRepository.findById(id)
    }

    override suspend fun deleteById(id: String) {
        return patientDataRepository.deleteById(id)
    }
}
