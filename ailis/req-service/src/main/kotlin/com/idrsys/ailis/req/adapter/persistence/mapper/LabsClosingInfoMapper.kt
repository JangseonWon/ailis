package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.query.LabsClosingDetailInfo
import com.idrsys.ailis.req.application.dto.query.LabsClosingSummaryInfo
import io.r2dbc.spi.Row
import java.math.BigDecimal
import java.time.LocalDate

internal fun Row.toLabsClosingSummaryInfo(): LabsClosingSummaryInfo {
    return LabsClosingSummaryInfo(
        tstReqDt = this.get("tst_req_dt", String::class.java)!!,
        labsReqAmt = this.get("labs_req_amt", BigDecimal::class.java) ?: BigDecimal.ZERO,
        genomeAmt = this.get("genome_amt", BigDecimal::class.java) ?: BigDecimal.ZERO,
        difExceptCancel = this.get("dif_except_cancel", BigDecimal::class.java) ?: BigDecimal.ZERO,
        difIncludeCancel = this.get("dif_include_cancel", BigDecimal::class.java) ?: BigDecimal.ZERO,
    )
}

internal fun Row.toLabsClosingDetailInfo(): LabsClosingDetailInfo {
    return LabsClosingDetailInfo(
        apiReqStgId = this.get("api_req_stg_id", String::class.java)!!,
        custTstReqNo = this.get("cust_tst_req_no", String::class.java)!!,
        custTstCd = this.get("cust_tst_cd", String::class.java)!!,
        labsPrice = this.get("labs_price", BigDecimal::class.java),
        reqCanYn = this.get("req_can_yn", java.lang.Boolean::class.java)?.booleanValue(),
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", java.lang.Long::class.java)!!.toLong(),
        tstCd = this.get("tst_cd", String::class.java)!!,
        genomePrice = this.get("genome_price", BigDecimal::class.java),
        tstReqStatCd = this.get("tst_req_stat_cd", String::class.java),
        diffAmt = this.get("diff_amt", BigDecimal::class.java),
    )
}
