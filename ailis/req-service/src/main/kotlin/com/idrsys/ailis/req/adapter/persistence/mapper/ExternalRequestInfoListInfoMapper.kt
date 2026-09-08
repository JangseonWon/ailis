package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.query.ExternalRequestListInfo
import com.idrsys.ailis.req.application.dto.query.PatientTstItemForStgInfo
import com.idrsys.ailis.req.domain.model.ExternalRequestInfo
import io.r2dbc.spi.Row
import java.time.LocalDate
import java.time.LocalDateTime

internal fun Row.toExternalRequestInfoListInfo(): ExternalRequestListInfo {
    return ExternalRequestListInfo(
        apiReqStgId = this.get("api_req_stg_id", String::class.java)!!,
        directAcctCd = this.get("direct_acct_cd", String::class.java)!!,
        directAcctNm = null,                                                  // service layer 에서 치환
        custCd = this.get("cust_cd", String::class.java)!!,
        custNm = this.get("cust_nm", String::class.java)!!,
        bizrno = this.get("bizrno", String::class.java),
        careInstNo = this.get("care_inst_no", String::class.java),
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", Long::class.java)!!.toLong(),
        custTstReqNo = this.get("cust_tst_req_no", String::class.java)!!,
        custTstReqNoShort = this.get("cust_tst_req_no_short", String::class.java),
        patNm = this.get("pat_nm", String::class.java)!!,
        hospChartNo = this.get("hosp_chart_no", String::class.java),
        mediSbjtNm = this.get("medi_sbjt_nm", String::class.java),
        sikRoom = this.get("sik_room", String::class.java),
        drNm = this.get("dr_nm", String::class.java),
        memo = this.get("memo", String::class.java),
        patGenderCd = this.get("pat_gender_cd", String::class.java),
        patAge = this.get("pat_age", Integer::class.java)?.toInt(),
        patBday = this.get("pat_bday", LocalDate::class.java),
        tstCd = this.get("tst_cd", String::class.java)!!,
        custTstCd = this.get("cust_tst_cd", String::class.java)!!,
        spcmCd = this.get("spcm_cd", String::class.java)!!,
        spcmNm = null,                                                      // service layer 에서 치환
        spcmTakeDt = this.get("spcm_take_dt", LocalDate::class.java),
        registDtime = this.get("regist_dtime", LocalDateTime::class.java),
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!,
        rawReqBody = this.get("raw_req_body", String::class.java),
        rgstCd = this.get("rgst_cd", String::class.java)!!
    )
}

internal fun Row.toExternalRequestInfo(): ExternalRequestInfo {
    return ExternalRequestInfo(
        apiReqStgId = this.get("api_req_stg_id", String::class.java),
        directAcctCd = this.get("direct_acct_cd", String::class.java)!!,
        custCd = this.get("cust_cd", String::class.java)!!,
        custNm = this.get("cust_nm", String::class.java)!!,
        bizrno = this.get("bizrno", String::class.java),
        careInstNo = this.get("care_inst_no", String::class.java),
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", java.lang.Long::class.java)!!.toLong(),
        custTstReqNo = this.get("cust_tst_req_no", String::class.java)!!,
        custTstReqNoShort = this.get("cust_tst_req_no_short", String::class.java),
        patNm = this.get("pat_nm", String::class.java)!!,
        hospChartNo = this.get("hosp_chart_no", String::class.java),
        mediSbjtNm = this.get("medi_sbjt_nm", String::class.java),
        sikRoom = this.get("sik_room", String::class.java),
        drNm = this.get("dr_nm", String::class.java),
        memo = this.get("memo", String::class.java),
        patGenderCd = this.get("pat_gender_cd", String::class.java),
        patAge = this.get("pat_age", java.lang.Integer::class.java)?.toInt(),
        patBday = this.get("pat_bday", LocalDate::class.java),
        tstCd = this.get("tst_cd", String::class.java)!!,
        custTstCd = this.get("cust_tst_cd", String::class.java)!!,
        spcmCd = this.get("spcm_cd", String::class.java)!!,
        spcmTakeDt = this.get("spcm_take_dt", LocalDate::class.java),
        registDtime = this.get("regist_dtime", LocalDateTime::class.java),
        rawReqBody = this.get("raw_req_body", String::class.java),
        registBy = this.get("regist_by", String::class.java),
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!,
        updateDtime = this.get("update_dtime", LocalDateTime::class.java)!!,
        rgstCd = this.get("rgst_cd", String::class.java)!!
    )
}

internal fun Row.toPatientTstItemForStgInfo(): PatientTstItemForStgInfo {
    return PatientTstItemForStgInfo(
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", java.lang.Long::class.java)!!.toLong(),
        directAcctCd = this.get("direct_acct_cd", String::class.java)!!,
        custCd = this.get("cust_cd", String::class.java),
        directAcctBar = this.get("direct_acct_bar", String::class.java),
        patNm = this.get("pat_nm", String::class.java),
        hospChartNo = this.get("hosp_chart_no", String::class.java),
        patGenderCd = this.get("pat_gender_cd", String::class.java),
        patAge = this.get("pat_age", java.lang.Integer::class.java)?.toInt(),
        patBday = this.get("pat_bday", LocalDate::class.java),
        mediSbjtNm = this.get("medi_sbjt_nm", String::class.java),
        drNm = this.get("dr_nm", String::class.java),
        sikRoom = this.get("sik_room", String::class.java),
        memo = this.get("memo", String::class.java),
        spcmTakeDt = this.get("spcm_take_dt", LocalDateTime::class.java),
        tstCd = this.get("tst_cd", String::class.java)!!,
        spcmCd = this.get("spcm_cd", String::class.java),
    )
}