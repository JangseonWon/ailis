package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.imedFileStg.ImedFileStgSaveCommand
import com.idrsys.ailis.req.application.dto.response.ImedFileStgResponse
import com.idrsys.ailis.req.application.required.repository.imedFileStg.ImedFileStgCustomRepository
import com.idrsys.ailis.req.application.required.repository.imedFileStg.ImedFileStgRepository
import com.idrsys.ailis.req.application.required.repository.patient.PatientCustomRepository
import com.idrsys.ailis.req.application.required.repository.patient.PatientRepository
import com.idrsys.ailis.req.application.usecase.ImedFileStgInnerUseCase
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.UUID

private val logger = KotlinLogging.logger {}

@Service
class ImedFileStgInnerService(
    private val imedFileStgRepository: ImedFileStgRepository,
    private val imedFileStgCustomRepository: ImedFileStgCustomRepository,
    private val patientCustomRepository: PatientCustomRepository,
    private val patientRepository: PatientRepository
) : ImedFileStgInnerUseCase {

    override suspend fun findBySession(tstReqDtNo: String, transmissionId: String): ImedFileStgResponse? {
        return imedFileStgCustomRepository.findBySession(tstReqDtNo, transmissionId)
    }

    override suspend fun save(command: ImedFileStgSaveCommand) {
        imedFileStgRepository.upsert(
            stgId = UUID.randomUUID().toString().uppercase(),
            tstReqDtNo = command.tstReqDtNo,
            transmissionId = command.transmissionId,
            fileTypeCd = command.fileTypeCd,
            atchGrupId = command.atchGrupId,
            creator = command.creator
        )

        // rbs_patient가 이미 존재하면 즉시 매핑 (실패해도 파일 저장은 완료된 것이므로 silent fail)
        try {
            val (tstReqDt, tstReqNo) = parseTstReqDtNo(command.tstReqDtNo)
            val patient = patientCustomRepository.findPatientEntityByTstReqDtAndTstReqNo(tstReqDt, tstReqNo)
            if (patient != null) {
                val reqRegYn = if (command.fileTypeCd == "IMED_REQ") true else null
                val agmtRegYn = if (command.fileTypeCd == "IMED_AGR") true else null
                patient.updateAtchFileGrupId(command.atchGrupId, command.creator, reqRegYn, agmtRegYn)
                patientRepository.save(patient)
                imedFileStgRepository.updateMappedYn(command.tstReqDtNo, command.transmissionId, true)
                logger.info { "[IMED] patient mapped: tstReqDtNo=${command.tstReqDtNo} atchGrupId=${command.atchGrupId} fileTypeCd=${command.fileTypeCd}" }
            } else {
                logger.info { "[IMED] patient not found yet, mapped_yn=false: tstReqDtNo=${command.tstReqDtNo}" }
            }
        } catch (ex: Exception) {
            logger.error(ex) { "[IMED] patient mapping failed (mapped_yn=false 유지): tstReqDtNo=${command.tstReqDtNo}" }
        }
    }

    private fun parseTstReqDtNo(tstReqDtNo: String): Pair<LocalDate, Long> {
        val tstReqDt = LocalDate.parse(tstReqDtNo.substring(0, 8), DateTimeFormatter.ofPattern("yyyyMMdd"))
        val tstReqNo = tstReqDtNo.substring(8).toLong()
        return tstReqDt to tstReqNo
    }
}
