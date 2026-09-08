package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.query.TstItemListInfo
import io.r2dbc.spi.Row
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Maps a [Row] to a [TstItemListInfo] object.
 * Note: custNm and directAcctNm are set to null and will be enriched later via sales-service.
 */
internal fun Row.toTstItemListInfo(): TstItemListInfo {
    return TstItemListInfo(
        tstItemId = this.get("tst_item_id", String::class.java)!!,
        reqDivCd = this.get("req_div_cd", String::class.java),
        reqStatCd = this.get("req_stat_cd", String::class.java),
        reqStatNm = null,  // Will be enriched later via base-service
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", Long::class.javaObjectType)!!,
        custCd = this.get("cust_cd", String::class.java)!!,
        custNm = null,  // Will be enriched later via sales-service
        directAcctCd = this.get("direct_acct_cd", String::class.java)!!,
        directAcctBar = this.get("direct_acct_bar", String::class.java),
        directAcctNm = null,  // Will be enriched later via sales-service
        patNm = this.get("pat_nm", String::class.java)!!,
        patBday = this.get("pat_bday", LocalDate::class.java),
        hospChartNo = this.get("hosp_chart_no", String::class.java),
        spcmCd = this.get("spcm_cd", String::class.java),
        spcmNm = this.get("spcm_nm", String::class.java),
        tstCd = this.get("tst_cd", String::class.java)!!,
        tstNm = this.get("tst_nm", String::class.java)!!,
        stndPrice = this.get("stnd_price", Integer::class.javaObjectType)?.toInt() ?: 0,
        demandCharge = this.get("demand_charge", Integer::class.javaObjectType)?.toInt() ?: 0,
        supval = this.get("supval", Integer::class.javaObjectType)?.toInt() ?: 0,
        addtax = this.get("addtax", Integer::class.javaObjectType)?.toInt() ?: 0,
        changedPrice = this.get("changed_price", Integer::class.javaObjectType)?.toInt(),
        chargeChangeCd = this.get("charge_change_cd", String::class.java),
        memo = this.get("memo", String::class.java),
        relTstReqNo = null,  // 추후 추가
        relTstReqDt = null,  // 추후 추가
        apprStep = this.get("appr_step", String::class.java),
        apprDtime = this.get("appr_dtime", LocalDateTime::class.java),
        apprStatCd = this.get("appr_stat_cd", String::class.java),
        creator = this.get("creator", String::class.java),
        createDtime = this.get("create_dtime", LocalDateTime::class.java),
        patAge = this.get("pat_age", Integer::class.javaObjectType)?.toInt(),
        patGenderCd = this.get("pat_gender_cd", String::class.java),
        mediSbjtNm = this.get("medi_sbjt_nm", String::class.java),
        insuCd = this.get("insu_cd", String::class.java),
        tstTatDt = this.get("tst_tat_dt", LocalDate::class.java),
        agmtRegYn = this.get("agmt_reg_yn", Boolean::class.javaObjectType) ?: false,
        reqRegYn = this.get("req_reg_yn", Boolean::class.javaObjectType) ?: false,
        limsRcvDtime = this.get("lims_rcv_dtime", LocalDateTime::class.java),
        limsTatDt = this.get("lims_tat_dt", LocalDate::class.java),
        awbNo = this.get("awb_no", String::class.java),
        awbCom = this.get("awb_com", String::class.java),
        awbComNm = null,  // Will be enriched later via base-service
    )
}
