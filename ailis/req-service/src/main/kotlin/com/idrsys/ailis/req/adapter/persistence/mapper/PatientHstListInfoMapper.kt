package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.query.PatientHstListInfo
import io.r2dbc.spi.Row
import java.time.LocalDate
import java.time.LocalDateTime

internal fun Row.toPatientHstListInfo(): PatientHstListInfo {
    return PatientHstListInfo(
        patientHstId = this.get("patient_hst_id", String::class.java)!!,
        tstReqDivCd = this.get("tst_req_div_cd", String::class.java),
        tstReqStatCd = this.get("tst_req_stat_cd", String::class.java),
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", Long::class.java)!!,
        directAcctCd = this.get("direct_acct_cd", String::class.java)!!,
        directAcctNm = null,                                                  // service layer 에서 치환
        custCd = this.get("cust_cd", String::class.java),
        custNm = null,                                                        // service layer 에서 치환
        patNm = this.get("pat_nm", String::class.java),
        hstMemo = this.get("hst_memo", String::class.java)!!,
        workDtime = this.get("work_dtime", LocalDateTime::class.java)!!
    )
}