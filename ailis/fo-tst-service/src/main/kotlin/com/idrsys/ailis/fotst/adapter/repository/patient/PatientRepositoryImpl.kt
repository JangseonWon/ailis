package com.idrsys.ailis.fotst.adapter.repository.patient

import com.idrsys.ailis.fotst.application.required.repository.patient.PatientRepository
import com.idrsys.ailis.fotst.domain.model.Patient
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
interface PatientDataRepository : CoroutineCrudRepository<Patient, String> {
    suspend fun findByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Patient?
}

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

    override suspend fun findByRequest(tstReqDt: LocalDate, tstReqNo: Long): Patient? {
        return patientDataRepository.findByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
    }

    override suspend fun deleteById(id: String) {
        patientDataRepository.deleteById(id)
    }
}
