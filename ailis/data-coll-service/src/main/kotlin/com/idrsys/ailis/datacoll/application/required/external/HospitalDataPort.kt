package com.idrsys.ailis.datacoll.application.required.external

import com.idrsys.ailis.datacoll.domain.model.hospital.*
import kotlinx.coroutines.flow.Flow

/**
 * External API port for fetching hospital data
 *
 * This will be implemented by an adapter that calls the government API (HIRA)
 */
interface HospitalDataPort {

    /**
     * Fetch hospital data by address and name
     *
     * @param hospNm Hospital name
     * @param sgguNm District name (시군구명)
     * @param emd Town name (읍면동)
     * @return Flow of hospital information
     */
    fun fetchHospitalDataByAddrAndName(hospNm: String, sgguNm: String, emd: String): Flow<HospitalInfo>

    /**
     * Fetch medical subject data by care institution number
     *
     * @param ykiho Encrypted care institution number (요양기관번호)
     * @return Flow of medical subject information
     */
    fun fetchMediSbjtData(ykiho: String): Flow<MediSbjtInfo>

    /**
     * Fetch device data by care institution number
     *
     * @param ykiho Encrypted care institution number (요양기관번호)
     * @return Flow of device information
     */
    fun fetchDeviceData(ykiho: String): Flow<DeviceInfo>

    /**
     * Fetch hospital closure data by year-month
     *
     * @param crtrYm Year-month in yyyyMM format
     * @return Flow of hospital closure information
     */
    fun fetchHospitalClosureData(crtrYm: String): Flow<HospitalClosureInfo>
}
