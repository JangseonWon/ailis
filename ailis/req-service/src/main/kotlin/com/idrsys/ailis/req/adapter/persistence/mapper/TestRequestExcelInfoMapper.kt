package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.query.TestRequestExcelInfo
import io.r2dbc.spi.Row
import java.time.LocalDate

internal fun Row.toTestRequestExcelInfo(): TestRequestExcelInfo {
    return TestRequestExcelInfo(
        tstReqStatCd = this.get("tst_req_stat_cd", String::class.java),
        tstReqDt     = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo     = this.get("tst_req_no", Long::class.java)!!,
        patNm        = this.get("pat_nm", String::class.java),
        patBday      = this.get("pat_bday", LocalDate::class.java),
        hospChartNo  = this.get("hosp_chart_no", String::class.java),
        directAcctCd = this.get("direct_acct_cd", String::class.java)!!,
        custCd       = this.get("cust_cd", String::class.java)!!,
        tstCd        = this.get("tst_cd", String::class.java)!!,
        tstNm        = this.get("tst_nm", String::class.java),
        spcmCd       = this.get("spcm_cd", String::class.java)
    )
}
