package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.query.PatientListInfo
import io.r2dbc.spi.Row
import java.time.LocalDate
import java.time.LocalDateTime

internal fun Row.toPatientListInfo(): PatientListInfo {
    return PatientListInfo(
        patientId = this.get("patient_id", String::class.java)!!,
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", Long::class.java)!!,
        tstReqStatCd = this.get("tst_req_stat_cd", String::class.java),
        tstReqStatNm = null,                                                   // service layer 에서 치환
        patNm = this.get("pat_nm", String::class.java),
        patBday = this.get("pat_bday", LocalDate::class.java),
        hospChartNo = this.get("hosp_chart_no", String::class.java),
        custCd = this.get("cust_cd", String::class.java)!!,
        custNm = null,                                                        // service layer 에서 치환
        directAcctCd = this.get("direct_acct_cd", String::class.java)!!,
        directAcctNm = null,                                                  // service layer 에서 치환
        patAge = this.get("pat_age", Int::class.javaObjectType),
        patGenderCd = this.get("pat_gender_cd", String::class.java),
        bzoffiCd = null,                                                      // service layer 에서 치환
        bzoffiNm = null,                                                       // service layer 에서 치환
        memo = this.get("memo", String::class.java),
        mediSbjtNm = this.get("medi_sbjt_nm", String::class.java),
        drNm = this.get("dr_nm", String::class.java),
        sikRoom = this.get("sik_room", String::class.java),
        creator = this.get("creator", String::class.java)!!,
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!
    )
}