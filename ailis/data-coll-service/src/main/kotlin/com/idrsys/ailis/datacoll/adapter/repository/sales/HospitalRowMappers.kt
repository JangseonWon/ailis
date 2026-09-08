package com.idrsys.ailis.datacoll.adapter.repository.sales

import com.idrsys.ailis.datacoll.domain.model.hospital.*
import io.r2dbc.spi.Row
import java.lang.Double
import java.lang.Long
import java.time.LocalDateTime

/**
 * Row mapper for HospitalMst
 */
internal fun Row.toCustWithHospitalMst(): CustWithHospitalMst = CustWithHospitalMst(
    custMstId = this.get("cust_mst_id", String::class.java)!!,
    careInstId = this.get("care_inst_id", String::class.java)!!,
    hospitalMst = this.get("hm_care_inst_id", String::class.java)?.let {
        this.toHospitalMst("hm_care_inst_id")
    },
)

/**
 * Row mapper for HospitalMst
 */
internal fun Row.toHospitalMst(careInstIdColName: String): HospitalMst = HospitalMst(
    careInstId = this.get(careInstIdColName, String::class.java)!!,
    encpCareInstNo = this.get("encp_care_inst_no", String::class.java)!!,
    careInstNo = this.get("care_inst_no", String::class.java),
    careInstNm = this.get("care_inst_nm", String::class.java)!!,
    asrtCd = this.get("asrt_cd", String::class.java),
    estbDivNm = this.get("estb_div_nm", String::class.java),
    sidoCd = this.get("sido_cd", String::class.java),
    sidoNm = this.get("sido_nm", String::class.java),
    sgguCd = this.get("sggu_cd", String::class.java),
    sgguNm = this.get("sggu_nm", String::class.java),
    emd = this.get("emd", String::class.java),
    zipcd = this.get("zipcd", String::class.java),
    addr = this.get("addr", String::class.java),
    telno = this.get("telno", String::class.java),
    hpUrl = this.get("hp_url", String::class.java),
    openDt = this.get("open_dt", String::class.java),
    closeDt = this.get("close_dt", String::class.java),
    drCnt = this.get("dr_cnt", Integer::class.java)?.toInt(),
    sickbedCnt = this.get("sickbed_cnt", Integer::class.java)?.toInt(),
    mapCodnX = this.get("map_codn_x", Double::class.java)?.toDouble(),
    mapCodnY = this.get("map_codn_y", Double::class.java)?.toDouble(),
    useYn = this.get("use_yn", Boolean::class.java)!!,
    creator = this.get("creator", String::class.java)!!,
    createDtime = this.get("create_dtime", LocalDateTime::class.java)!!,
    updater = this.get("updater", String::class.java)!!,
    updateDtime = this.get("update_dtime", LocalDateTime::class.java)!!
)

/**
 * Row mapper for HospitalMediSbjt
 */
internal fun Row.toHospitalMediSbjt(): HospitalMediSbjt = HospitalMediSbjt(
    hospMediSbjtId = this.get("hosp_medi_sbjt_id", Long::class.java)?.toLong(),
    careInstId = this.get("care_inst_id", String::class.java),
    mediSbjtCd = this.get("medi_sbjt_cd", String::class.java)!!,
    mediSbjtNm = this.get("medi_sbjt_nm", String::class.java),
    mediSbjtMdspCnt = this.get("medi_sbjt_mdsp_cnt", Integer::class.java)?.toInt(),
    selcareDrCnt = this.get("selcare_dr_cnt", Integer::class.java)?.toInt(),
    useYn = this.get("use_yn", Boolean::class.java)!!,
    creator = this.get("creator", String::class.java)!!,
    createDtime = this.get("create_dtime", LocalDateTime::class.java)!!,
    updater = this.get("updater", String::class.java)!!,
    updateDtime = this.get("update_dtime", LocalDateTime::class.java)!!
)

/**
 * Row mapper for HospitalDevice
 */
internal fun Row.toHospitalDevice(): HospitalDevice = HospitalDevice(
    hospDeviceId = this.get("hosp_device_id", Long::class.java)?.toLong(),
    careInstId = this.get("care_inst_id", String::class.java),
    deviceCd = this.get("device_cd", String::class.java)!!,
    deviceNm = this.get("device_nm", String::class.java),
    deviceCnt = this.get("device_cnt", Integer::class.java)?.toInt(),
    useYn = this.get("use_yn", Boolean::class.java)!!,
    creator = this.get("creator", String::class.java)!!,
    createDtime = this.get("create_dtime", LocalDateTime::class.java)!!,
    updater = this.get("updater", String::class.java)!!,
    updateDtime = this.get("update_dtime", LocalDateTime::class.java)!!
)
