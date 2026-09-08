package com.idrsys.ailis.datacoll.application.required.repository

import com.idrsys.ailis.datacoll.domain.model.hospital.*
import kotlinx.coroutines.flow.Flow

/**
 * Repository for hospital data synchronization
 *
 * Uses SALES_DB_CLIENT for all operations
 */
interface HospitalDataRepository {

    // ========================================
    // HospitalMst queries
    // ========================================

    /**
     * Find hospital master by care institution ID
     */
    fun findAllCustWithHospitalMst(): Flow<CustWithHospitalMst>

    /**
     * Find hospital master by encrypted care institution number
     */
    suspend fun findHospitalMstByEncpCareInstNo(encpCareInstNo: String): HospitalMst?

    /**
     * Upsert hospital master
     * - If hospital with same encpCareInstNo exists, update
     * - Otherwise, insert new record
     */
    suspend fun upsertHospitalMst(hospitalMst: HospitalMst): HospitalMst

    // ========================================
    // HospitalMediSbjt queries
    // ========================================

    /**
     * Find medical subject by care institution ID and subject code
     */
    suspend fun findMediSbjtByCareInstIdAndCode(
        careInstId: String,
        mediSbjtCd: String
    ): HospitalMediSbjt?

    /**
     * Find all medical subject codes by care institution ID
     */
    fun findAllMediSbjtCodesByCareInstId(careInstId: String): Flow<String>

    /**
     * Upsert hospital medical subject
     * - If subject with same careInstId+mediSbjtCd exists, update
     * - Otherwise, insert new record
     */
    suspend fun upsertHospitalMediSbjt(mediSbjt: HospitalMediSbjt): HospitalMediSbjt

    /**
     * Delete medical subjects by care institution ID where code NOT IN given codes
     * Used for orphan record cleanup
     */
    suspend fun deleteMediSbjtByCareInstIdAndCodesNotIn(
        careInstId: String,
        codes: List<String>
    ): Int

    // ========================================
    // HospitalDevice queries
    // ========================================

    /**
     * Find device by care institution ID and device code
     */
    suspend fun findDeviceByCareInstIdAndCode(
        careInstId: String,
        deviceCd: String
    ): HospitalDevice?

    /**
     * Find all device codes by care institution ID
     */
    suspend fun findAllDeviceCodesByCareInstId(careInstId: String): List<String>

    /**
     * Upsert hospital device
     * - If device with same careInstId+deviceCd exists, update
     * - Otherwise, insert new record
     */
    suspend fun upsertHospitalDevice(device: HospitalDevice): HospitalDevice

    /**
     * Delete devices by care institution ID where code NOT IN given codes
     * Used for orphan record cleanup
     */
    suspend fun deleteDeviceByCareInstIdAndCodesNotIn(
        careInstId: String,
        codes: List<String>
    ): Int
}
