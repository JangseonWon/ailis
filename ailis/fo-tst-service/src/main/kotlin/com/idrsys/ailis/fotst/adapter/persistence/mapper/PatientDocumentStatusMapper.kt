package com.idrsys.ailis.fotst.adapter.persistence.mapper

import com.idrsys.ailis.fotst.application.dto.query.PatientDocumentStatusInfo
import io.r2dbc.spi.Row
import java.time.LocalDate

internal fun Row.toPatientDocumentStatus(): PatientDocumentStatusInfo {
    return PatientDocumentStatusInfo(
        tstReqStatCd = this.get("tst_req_stat_cd", String::class.java),
        tstReqDivCd = this.get("tst_req_div_cd", String::class.java),
        patientId = this.get("patient_id", String::class.java)!!,
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)?.toString(),
        tstReqNo = this.get("tst_req_no", String::class.java),
        custCd = this.get("cust_cd", String::class.java)!!,
        custNm = null,
        directAcctCd = this.get("direct_acct_cd", String::class.java)!!,
        directAcctNm = null,
        patNm = this.get("pat_nm", String::class.java),
        bzoffiCd = null,
        bzoffiNm = null,
        atchFileGrupId = this.get("atch_file_grup_id", String::class.java),
        reqRegYn = this.get("req_reg_yn", Boolean::class.java),
        agmtRegYn = this.get("agmt_reg_yn", Boolean::class.java),
        files = emptyList()
    )
}
