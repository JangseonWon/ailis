package com.idrsys.ailis.datacoll.application.usecase

import com.idrsys.ailis.datacoll.domain.model.hospital.*
import kotlinx.coroutines.flow.Flow

/**
 * Hospital Data Synchronization Use Case
 *
 * Handles business logic for hospital data synchronization from external API
 */
interface HospitalDataSyncUseCase {

    // ========================================
    // Data Types
    // ========================================

    /**
     * Target data: API response data for database sync
     */
    data class TargetData(
        val custMstId: String,
        val careInstId: String,
        val existingCareInstId: String,  // Existing HospitalMst's careInstId
        val ykiho: String,
        val hospitalInfoList: List<HospitalInfo>,
        val mediSbjtList: List<MediSbjtInfo>,
        val deviceList: List<DeviceInfo>
    )

    /**
     * Closure update data: Hospital closure date update data
     */
    data class ClosureUpdateData(
        val hospitalMst: HospitalMst,
        val closureDate: String
    )

    // ========================================
    // Reader Methods
    // ========================================

    /**
     * Read all customers with hospital master data
     *
     * Filters out:
     * - Customers without HospitalMst
     * - HospitalMst with blank sgguNm or emd
     */
    suspend fun readCustomersWithHospitalMst(): Flow<CustWithHospitalMst>

    /**
     * Read hospital closure data from external API
     */
    suspend fun readHospitalClosureData(yyyyMM: String): Flow<HospitalClosureInfo>

    // ========================================
    // Processor Methods
    // ========================================

    /**
     * Process hospital data by calling external APIs
     *
     * Steps:
     * 1. Extract hospital info from custWithHospitalMst
     * 2. Call external API for hospital info
     * 3. Call external API for medical subjects
     * 4. Call external API for devices
     * 5. Return TargetData with all API responses
     *
     * @return TargetData if successful, null if should skip
     */
    suspend fun processHospitalData(custWithHospitalMst: CustWithHospitalMst): TargetData?

    /**
     * Process hospital closure data
     *
     * Steps:
     * 1. Find HospitalMst by ykiho
     * 2. Parse closure date
     * 3. Return ClosureUpdateData
     *
     * @return ClosureUpdateData if successful, null if should skip
     */
    suspend fun processClosureData(closureInfo: HospitalClosureInfo): ClosureUpdateData?

    // ========================================
    // Writer Methods
    // ========================================

    /**
     * Write hospital data to database in a transaction
     *
     * Steps:
     * 1. Upsert HospitalMst
     * 2. Sync Medical Subjects (upsert + orphan deletion)
     * 3. Sync Devices (upsert + orphan deletion)
     */
    suspend fun writeHospitalData(chunk: List<TargetData>)

    /**
     * Write hospital closure data to database in a transaction
     */
    suspend fun writeClosureData(chunk: List<ClosureUpdateData>)
}
