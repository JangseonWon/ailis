package com.idrsys.ailis.datacoll.domain.model.hospital

import java.time.LocalDateTime

/**
 * Hospital master data - mirrors sales_scm.scs_hosp_mst
 */
data class HospitalMst(
    val careInstId: String,
    val encpCareInstNo: String,
    val careInstNo: String?,
    val careInstNm: String,
    val asrtCd: String?,
    val estbDivNm: String?,
    val sidoCd: String?,
    val sidoNm: String?,
    val sgguCd: String?,
    val sgguNm: String?,
    val emd: String?,
    val zipcd: String?,
    val addr: String?,
    val telno: String?,
    val hpUrl: String?,
    val openDt: String?,
    val closeDt: String?,
    val drCnt: Int?,
    val sickbedCnt: Int?,
    val mapCodnX: Double?,
    val mapCodnY: Double?,
    val useYn: Boolean,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)

/**
 * Hospital medical subject data - mirrors sales_scm.scs_hosp_medi_sbjt
 */
data class HospitalMediSbjt(
    val hospMediSbjtId: Long?,
    val careInstId: String?,
    val mediSbjtCd: String,
    val mediSbjtNm: String?,
    val mediSbjtMdspCnt: Int?,
    val selcareDrCnt: Int?,
    val useYn: Boolean,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)

/**
 * Hospital device data - mirrors sales_scm.scs_hosp_device
 */
data class HospitalDevice(
    val hospDeviceId: Long?,
    val careInstId: String?,
    val deviceCd: String,
    val deviceNm: String?,
    val deviceCnt: Int?,
    val useYn: Boolean,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)

/**
 * Customer with care institution ID
 */
data class CustCareInstId(
    val custMstId: String,
    val careInstId: String
)

/**
 * Customer with HospitalMst data
 * Used for optimized reader query
 */
data class CustWithHospitalMst(
    val custMstId: String,
    val careInstId: String,
    val hospitalMst: HospitalMst?  // NULL if LEFT JOIN returns no match
)
