package com.idrsys.ailis.datacoll.application.service

import com.idrsys.ailis.datacoll.application.required.external.HospitalDataPort
import com.idrsys.ailis.datacoll.application.required.repository.HospitalDataRepository
import com.idrsys.ailis.datacoll.application.usecase.HospitalDataSyncUseCase
import com.idrsys.ailis.datacoll.domain.model.hospital.*
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.flow.*
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.stereotype.Service
import org.springframework.transaction.reactive.TransactionalOperator
import org.springframework.transaction.reactive.executeAndAwait
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Hospital Data Synchronization Service
 *
 * Implementation of HospitalDataSyncUseCase
 *
 * Responsibilities:
 * - Read customer and hospital data from repository
 * - Process data by calling external APIs
 * - Write synchronized data to database
 */
@Service
class HospitalDataSyncService(
    private val hospitalDataRepository: HospitalDataRepository,
    private val hospitalDataPort: HospitalDataPort,
    @Qualifier("SALES_TX_OPERATOR") private val transactionalOperator: TransactionalOperator
) : HospitalDataSyncUseCase {

    private val log = KotlinLogging.logger {}

    companion object {
        private const val BATCH_USER = "batch"
    }

    // ========================================
    // Reader Logic
    // ========================================

    override suspend fun readCustomersWithHospitalMst(): Flow<CustWithHospitalMst> {
        log.info { "Starting to read customers with hospital master data" }

        return hospitalDataRepository.findAllCustWithHospitalMst().filter {
            if (it.hospitalMst == null) {
                log.warn { "HospitalMst not found for careInstId: ${it.careInstId}" }
                false
            } else {
                // Validate sgguNm and emd
                if (it.hospitalMst.sgguNm.isNullOrBlank() || it.hospitalMst.emd.isNullOrBlank()) {
                    log.warn { "sgguNm or emd is blank for hospNm: ${it.hospitalMst.careInstNm}" }
                    false
                } else {
                    true
                }
            }
        }
    }

    override suspend fun readHospitalClosureData(yyyyMM: String): Flow<HospitalClosureInfo> {
        log.info { "Starting to read hospital closure data for yyyyMM: $yyyyMM" }
        return hospitalDataPort.fetchHospitalClosureData(yyyyMM)
    }

    // ========================================
    // Processor Logic
    // ========================================

    override suspend fun processHospitalData(custWithHospitalMst: CustWithHospitalMst): HospitalDataSyncUseCase.TargetData? {
        val hospitalMst = custWithHospitalMst.hospitalMst!!  // Already filtered in reader

        return try {
            log.info { "Processing careInstId: ${hospitalMst.careInstId}" }

            val ykiho = hospitalMst.encpCareInstNo
            val hospNm = hospitalMst.careInstNm
            val sgguNm = hospitalMst.sgguNm!!  // Already validated in reader
            val emd = hospitalMst.emd!!        // Already validated in reader

            // Call external API - Hospital info
            val hospitalInfoList = hospitalDataPort
                .fetchHospitalDataByAddrAndName(hospNm, sgguNm, emd)
                .toList()

            if (hospitalInfoList.isEmpty()) {
                log.warn { "No hospital info found from API for: $hospNm" }
                return null  // skip
            }

            // Call external API - Medical subjects
            val mediSbjtList = hospitalDataPort
                .fetchMediSbjtData(ykiho)
                .toList()

            // Call external API - Devices
            val deviceList = hospitalDataPort
                .fetchDeviceData(ykiho)
                .toList()

            log.info { "API calls completed for careInstId: ${hospitalMst.careInstId}" }

            HospitalDataSyncUseCase.TargetData(
                custMstId = custWithHospitalMst.custMstId,
                careInstId = hospitalMst.careInstId,
                existingCareInstId = hospitalMst.careInstId,
                ykiho = ykiho,
                hospitalInfoList = hospitalInfoList,
                mediSbjtList = mediSbjtList,
                deviceList = deviceList
            )
        } catch (e: Exception) {
            log.error(e) { "Failed to process custMstId: ${custWithHospitalMst.custMstId}" }
            throw e
        }
    }

    override suspend fun processClosureData(closureInfo: HospitalClosureInfo): HospitalDataSyncUseCase.ClosureUpdateData? {
        return try {
            val hospitalMst = hospitalDataRepository.findHospitalMstByEncpCareInstNo(closureInfo.ykiho)
            if (hospitalMst == null) {
                log.warn { "HospitalMst not found for closure info ykiho: ${closureInfo.ykiho}" }
                return null  // skip
            }

            val closureDate = closureInfo.cnclDd?.toString()?.let {
                LocalDate.parse(it, DateTimeFormatter.ofPattern("yyyyMMdd")).toString()
            }

            if (closureDate == null) {
                log.warn { "Invalid closure date for hospital: ${closureInfo.yadmNm}" }
                return null  // skip
            }

            HospitalDataSyncUseCase.ClosureUpdateData(
                hospitalMst = hospitalMst,
                closureDate = closureDate
            )
        } catch (e: Exception) {
            log.error(e) { "Failed to process closure info for ykiho: ${closureInfo.ykiho}" }
            throw e
        }
    }

    // ========================================
    // Writer Logic
    // ========================================

    override suspend fun writeHospitalData(chunk: List<HospitalDataSyncUseCase.TargetData>) {
        transactionalOperator.executeAndAwait {
            chunk.forEach { targetData ->
                try {
                    // 1. Upsert HospitalMst
                    targetData.hospitalInfoList.forEach { hospitalInfo ->
                        upsertHospitalMst(hospitalInfo, targetData.existingCareInstId)
                    }

                    // 2. Sync Medical Subjects
                    syncMedicalSubjects(
                        careInstId = targetData.existingCareInstId,
                        ykiho = targetData.ykiho,
                        mediSbjtList = targetData.mediSbjtList
                    )

                    // 3. Sync Devices
                    syncDevices(
                        careInstId = targetData.existingCareInstId,
                        ykiho = targetData.ykiho,
                        deviceList = targetData.deviceList
                    )

                    log.info { "Successfully synced custMstId: ${targetData.custMstId}, count: ${targetData.hospitalInfoList.size}" }
                } catch (e: Exception) {
                    log.error(e) { "Failed to write data for custMstId: ${targetData.custMstId}, count: ${targetData.hospitalInfoList.size}" }
                    throw e  // Rollback transaction
                }
            }
        }

        log.info { "Chunk write completed: ${chunk.size} items" }
    }

    override suspend fun writeClosureData(chunk: List<HospitalDataSyncUseCase.ClosureUpdateData>) {
        transactionalOperator.executeAndAwait {
            chunk.forEach { updateData ->
                try {
                    val updated = updateData.hospitalMst.copy(
                        closeDt = updateData.closureDate,
                        updater = BATCH_USER,
                        updateDtime = LocalDateTime.now()
                    )
                    hospitalDataRepository.upsertHospitalMst(updated)
                    log.debug { "Updated closure date for hospital: ${updateData.hospitalMst.careInstNm} to ${updateData.closureDate}" }
                } catch (e: Exception) {
                    log.error(e) { "Failed to update closure date for careInstId: ${updateData.hospitalMst.careInstId}" }
                    throw e
                }
            }
        }

        log.info { "Closure data chunk write completed: ${chunk.size} items" }
    }

    // ========================================
    // Helper Methods
    // ========================================

    private suspend fun upsertHospitalMst(hospitalInfo: HospitalInfo, careInstId: String) {
        val existing = hospitalDataRepository.findHospitalMstByEncpCareInstNo(hospitalInfo.ykiho)
        val now = LocalDateTime.now()

        val hospitalMst = if (existing != null) {
            // Update existing
            existing.copy(
                asrtCd = hospitalInfo.clCd,
                encpCareInstNo = hospitalInfo.ykiho,
                careInstNm = hospitalInfo.yadmNm,
                addr = hospitalInfo.addr,
                sidoCd = hospitalInfo.sidoCd,
                sidoNm = hospitalInfo.sidoCdNm,
                sgguCd = hospitalInfo.sgguCd,
                sgguNm = hospitalInfo.sgguCdNm,
                emd = hospitalInfo.emdongNm,
                zipcd = hospitalInfo.postNo,
                telno = hospitalInfo.telno,
                hpUrl = hospitalInfo.hospUrl,
                openDt = hospitalInfo.estbDd,
                drCnt = hospitalInfo.drTotCnt,
                mapCodnX = hospitalInfo.xPos,
                mapCodnY = hospitalInfo.yPos,
                updater = BATCH_USER,
                updateDtime = now
            )
        } else {
            // Create new
            HospitalMst(
                careInstId = careInstId,
                careInstNm = hospitalInfo.yadmNm,
                encpCareInstNo = hospitalInfo.ykiho,
                addr = hospitalInfo.addr,
                telno = hospitalInfo.telno,
                hpUrl = hospitalInfo.hospUrl,
                sidoCd = hospitalInfo.sidoCd,
                sidoNm = hospitalInfo.sidoCdNm,
                sgguCd = hospitalInfo.sgguCd,
                sgguNm = hospitalInfo.sgguCdNm,
                zipcd = hospitalInfo.postNo,
                openDt = hospitalInfo.estbDd,
                drCnt = hospitalInfo.drTotCnt,
                mapCodnX = hospitalInfo.xPos,
                mapCodnY = hospitalInfo.yPos,
                useYn = true,
                creator = BATCH_USER,
                createDtime = now,
                updater = BATCH_USER,
                updateDtime = now,
                emd = hospitalInfo.emdongNm,
                asrtCd = hospitalInfo.clCd,
                closeDt = null,
                estbDivNm = null,
                sickbedCnt = null,
                careInstNo = null
            )
        }

        hospitalDataRepository.upsertHospitalMst(hospitalMst)
        log.debug { "Upserted hospital: ${hospitalInfo.yadmNm}" }
    }

    private suspend fun syncMedicalSubjects(
        careInstId: String,
        ykiho: String,
        mediSbjtList: List<MediSbjtInfo>
    ) {
        val apiSbjtCds = mutableListOf<String>()
        val now = LocalDateTime.now()

        // Upsert data from API
        mediSbjtList.forEach { sbjtInfo ->
            apiSbjtCds.add(sbjtInfo.dgsbjtCd)

            val existing = hospitalDataRepository.findMediSbjtByCareInstIdAndCode(
                careInstId,
                sbjtInfo.dgsbjtCd
            )

            val mediSbjt = if (existing != null) {
                existing.copy(
                    mediSbjtCd = sbjtInfo.dgsbjtCd,
                    mediSbjtNm = sbjtInfo.dgsbjtCdNm,
                    mediSbjtMdspCnt = sbjtInfo.dgsbjtPrSdrCnt,
                    updater = BATCH_USER,
                    updateDtime = now
                )
            } else {
                HospitalMediSbjt(
                    hospMediSbjtId = null,
                    careInstId = careInstId.take(50),
                    mediSbjtCd = sbjtInfo.dgsbjtCd,
                    mediSbjtNm = sbjtInfo.dgsbjtCdNm,
                    mediSbjtMdspCnt = sbjtInfo.dgsbjtPrSdrCnt,
                    selcareDrCnt = null,
                    useYn = true,
                    creator = BATCH_USER,
                    createDtime = now,
                    updater = BATCH_USER,
                    updateDtime = now
                )
            }

            hospitalDataRepository.upsertHospitalMediSbjt(mediSbjt)
        }

        // Delete orphaned records
        val existingCodes = hospitalDataRepository.findAllMediSbjtCodesByCareInstId(careInstId).toList()
        val codesToDelete = existingCodes - apiSbjtCds.toSet()
        if (codesToDelete.isNotEmpty()) {
            val deletedCount = hospitalDataRepository.deleteMediSbjtByCareInstIdAndCodesNotIn(
                careInstId,
                codesToDelete
            )
            log.debug { "Deleted $deletedCount orphaned medical subjects for careInstId: $careInstId" }
        }
    }

    private suspend fun syncDevices(
        careInstId: String,
        ykiho: String,
        deviceList: List<DeviceInfo>
    ) {
        val apiDeviceCds = mutableListOf<String>()
        val now = LocalDateTime.now()

        // Upsert data from API
        deviceList.forEach { deviceInfo ->
            apiDeviceCds.add(deviceInfo.oftCd)

            val existing = hospitalDataRepository.findDeviceByCareInstIdAndCode(
                careInstId,
                deviceInfo.oftCd
            )

            val device = if (existing != null) {
                existing.copy(
                    deviceCd = deviceInfo.oftCd,
                    deviceNm = deviceInfo.oftCdNm,
                    deviceCnt = deviceInfo.oftCnt,
                    updater = BATCH_USER,
                    updateDtime = now
                )
            } else {
                HospitalDevice(
                    hospDeviceId = null,
                    careInstId = careInstId,
                    deviceCd = deviceInfo.oftCd,
                    deviceNm = deviceInfo.oftCdNm,
                    deviceCnt = deviceInfo.oftCnt,
                    useYn = true,
                    creator = BATCH_USER,
                    createDtime = now,
                    updater = BATCH_USER,
                    updateDtime = now
                )
            }

            hospitalDataRepository.upsertHospitalDevice(device)
        }

        // Delete orphaned records
        val existingCodes = hospitalDataRepository.findAllDeviceCodesByCareInstId(careInstId)
        val codesToDelete = existingCodes - apiDeviceCds.toSet()
        if (codesToDelete.isNotEmpty()) {
            val deletedCount = hospitalDataRepository.deleteDeviceByCareInstIdAndCodesNotIn(
                careInstId,
                codesToDelete
            )
            log.debug { "Deleted $deletedCount orphaned devices for careInstId: $careInstId" }
        }
    }
}
