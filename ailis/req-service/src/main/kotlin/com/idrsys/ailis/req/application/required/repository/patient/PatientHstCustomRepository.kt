package com.idrsys.ailis.req.application.required.repository.patient

import com.idrsys.ailis.req.application.dto.query.PatientHstListInfo
import com.idrsys.ailis.req.application.dto.request.patient.PatientHstSearchParam
import org.springframework.data.domain.Pageable
import java.time.LocalDate

interface PatientHstCustomRepository {
    suspend fun deleteByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Int
    suspend fun countPatientHsts(searchParam: PatientHstSearchParam): Long
    suspend fun findPatientHsts(searchParam: PatientHstSearchParam, pageable: Pageable = Pageable.unpaged()): List<PatientHstListInfo>
}