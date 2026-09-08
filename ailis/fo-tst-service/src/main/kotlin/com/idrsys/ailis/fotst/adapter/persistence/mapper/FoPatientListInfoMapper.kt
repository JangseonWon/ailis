package com.idrsys.ailis.fotst.adapter.persistence.mapper

import com.idrsys.ailis.fotst.application.dto.query.FoPatientListInfo
import io.r2dbc.spi.Row
import java.time.LocalDate

internal fun Row.toFoPatientListInfo(): FoPatientListInfo {
    return FoPatientListInfo(
        patientId = this.get("patient_id", String::class.java)!!,
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", Long::class.java)!!,
        patBday = this.get("pat_bday", LocalDate::class.java),
        patNm = this.get("pat_nm", String::class.java),
        hospChartNo = this.get("hosp_chart_no", String::class.java),
        tstReqStatCd = this.get("tst_req_stat_cd", String::class.java),
        directAcctCd = this.get("direct_acct_cd", String::class.java)!!,
        custCd = this.get("cust_cd", String::class.java)!!,
        patAge = this.get("pat_age", Integer::class.java)?.toInt(),
        patGenderCd = this.get("pat_gender_cd", String::class.java),
    )
}
