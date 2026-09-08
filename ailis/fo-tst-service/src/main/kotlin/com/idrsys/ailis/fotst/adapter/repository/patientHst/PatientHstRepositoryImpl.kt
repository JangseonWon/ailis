package com.idrsys.ailis.fotst.adapter.repository.patientHst

import com.idrsys.ailis.fotst.application.required.repository.patientHst.PatientHstRepository
import com.idrsys.ailis.fotst.domain.model.PatientHst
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
}
