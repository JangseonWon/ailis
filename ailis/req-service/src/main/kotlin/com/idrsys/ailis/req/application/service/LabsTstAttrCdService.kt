package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.response.LabsTstAttrCdSyncResponse
import com.idrsys.ailis.req.application.required.external.LabsGenomeCodeListPort
import com.idrsys.ailis.req.application.required.repository.labsTstAttrCd.LabsTstAttrCdRepository
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

private val log = KotlinLogging.logger {}

@Service
class LabsTstAttrCdService(
    private val labsGenomeCodeListPort: LabsGenomeCodeListPort,
    private val labsTstAttrCdRepository: LabsTstAttrCdRepository
) {

    @Transactional
    suspend fun sync(): LabsTstAttrCdSyncResponse {
        val items = labsGenomeCodeListPort.fetchCodeList()
        log.info { "GenomeCodeList 조회 완료: ${items.size}건" }

        val deleted = labsTstAttrCdRepository.deleteAll()
        log.info { "기존 데이터 삭제: ${deleted}건" }

        val inserted = labsTstAttrCdRepository.insertAll(items)
        log.info { "신규 데이터 저장: ${inserted}건" }

        return LabsTstAttrCdSyncResponse(syncedCount = inserted)
    }
}
