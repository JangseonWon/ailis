package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.query.StandardChargeInfo
import com.idrsys.ailis.req.application.dto.query.TstItemInfo
import com.idrsys.ailis.req.application.dto.query.TstItemWithPatientInfo
import io.r2dbc.spi.Row
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Maps a [Row] to a [TstItemInfo] object.
 */
internal fun Row.toTstItemInfo(): TstItemInfo {
    return TstItemInfo(
        tstItemId = this.get("tst_item_id", String::class.java)!!,
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", Long::class.java)!!,
        tstCd = this.get("tst_cd", String::class.java)!!,
        tstNm = this.get("tst_nm", String::class.java)!!,
        tstReqPathCd = this.get("tst_req_path_cd", String::class.java),
        tstReqDivCd = this.get("tst_req_div_cd", String::class.java),
        tstReqStatCd = this.get("tst_req_stat_cd", String::class.java),
        spcmCd = this.get("spcm_cd", String::class.java),
        spcmNm = this.get("spcm_nm", String::class.java),
        emerYn = this.get("emer_yn", Boolean::class.java)!!,
        retstNum = this.get("retst_num", Int::class.java)!!,
        tstStat1Cd = this.get("tst_stat1_cd", String::class.java)!!,
        tstStat2Cd = this.get("tst_stat2_cd", String::class.java)!!,
        tstRstTypeId = this.get("tst_rst_type_id", String::class.java)!!,
        insurePrice = this.get("insure_price", BigDecimal::class.java)!!,
        stndPrice = this.get("stnd_price", BigDecimal::class.java)!!,
        crcyCd = this.get("crcy_cd", String::class.java)!!,
        demandCharge = this.get("demand_charge", BigDecimal::class.java)!!,
        supval = this.get("supval", BigDecimal::class.java)!!,
        addtax = this.get("addtax", BigDecimal::class.java)!!,
        demandPriceUpdateYn = this.get("demand_price_update_yn", Boolean::class.java)!!,
        demandPriceUpdateDtime = this.get("demand_price_update_dtime", LocalDateTime::class.java),
        closingCd = this.get("closing_cd", String::class.java),
        closingDtime = this.get("closing_dtime", LocalDateTime::class.java),
        exrtId = this.get("exrt_id", Long::class.javaObjectType),
        closingDemandCharge = this.get("closing_demand_charge", BigDecimal::class.java),
        closingSupval = this.get("closing_supval", BigDecimal::class.java),
        closingAddtax = this.get("closing_addtax", BigDecimal::class.java),
        chargeChangeCd = this.get("charge_change_cd", String::class.java),
        closingMemo = this.get("closing_memo", String::class.java),
        closingUser = this.get("closing_user", String::class.java),
        awbNo = this.get("awb_no", String::class.java),
        awbCom = this.get("awb_com", String::class.java),
        limsApplyCd = this.get("lims_apply_cd", String::class.java)!!,
        limsApplyDtime = this.get("lims_apply_dtime", LocalDateTime::class.java),
        tstTatDt = this.get("tst_tat_dt", LocalDate::class.java),
        creator = this.get("creator", String::class.java)!!,
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!,
        updater = this.get("updater", String::class.java)!!,
        updateDtime = this.get("update_dtime", LocalDateTime::class.java)!!
    )
}

/**
 * Maps a [Row] (rbs_tst_item JOIN rbs_patient JOIN bts_item) to [TstItemWithPatientInfo].
 */
internal fun Row.toTstItemWithPatientInfo(): TstItemWithPatientInfo {
    return TstItemWithPatientInfo(
        tstItemId = this.get("tst_item_id", String::class.java)!!,
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", Long::class.java)!!,
        tstCd = this.get("tst_cd", String::class.java)!!,
        tstNm = this.get("tst_nm", String::class.java)!!,
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!,
        custCd = this.get("cust_cd", String::class.java)!!,
        directAcctCd = this.get("direct_acct_cd", String::class.java)!!,
        patNm = this.get("pat_nm", String::class.java),
        patGenderCd = this.get("pat_gender_cd", String::class.java),
        patBday = this.get("pat_bday", LocalDate::class.java),
        patAge = this.get("pat_age", Int::class.javaObjectType),
        hospChartNo = this.get("hosp_chart_no", String::class.java),
        mediSbjtNm = this.get("medi_sbjt_nm", String::class.java),
        drNm = this.get("dr_nm", String::class.java),
        sikRoom = this.get("sik_room", String::class.java),
        memo = this.get("memo", String::class.java),
        spcmTakeDt = this.get("spcm_take_dt", LocalDate::class.java),
        spcmCnt = this.get("spcm_cnt", Int::class.javaObjectType),
    )
}

/**
 * Maps a [Row] from BTS_STND_CHARGE to [StandardChargeInfo].
 */
internal fun Row.toStandardChargeInfo(): StandardChargeInfo {
    return StandardChargeInfo(
        tstCd = this.get("tst_cd", String::class.java)!!,
        stndPrice = this.get("stnd_price", BigDecimal::class.java) ?: BigDecimal.ZERO,
        insurePrice = this.get("insure_price", BigDecimal::class.java) ?: BigDecimal.ZERO,
        supval = this.get("supval", BigDecimal::class.java) ?: BigDecimal.ZERO,
        addtax = this.get("addtax", BigDecimal::class.java) ?: BigDecimal.ZERO
    )
}
