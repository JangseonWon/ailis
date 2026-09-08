package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.query.TstReportInfo
import io.r2dbc.spi.Row
import java.time.LocalDate
import java.time.LocalDateTime

internal fun Row.toTstReportInfo(): TstReportInfo {
    return TstReportInfo(
        tstReportId = this.get("tst_report_id", String::class.java)!!,
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", Long::class.java)!!,
        tstCd = this.get("tst_cd", String::class.java)!!,
        transmissionId = this.get("transmission_id", String::class.java),
        memo = this.get("memo", String::class.java),
        limsRcvDtime = this.get("lims_rcv_dtime", LocalDateTime::class.java),
        rstShort = this.get("rst_short", String::class.java),
        rstTxt = this.get("rst_txt", String::class.java),
        atchGrupId = this.get("atch_grup_id", String::class.java),
        rstUrl = this.get("rst_url", String::class.java),
        deliveryYn = this.get("delivery_yn", Boolean::class.java) ?: false,
        deliveryCd = this.get("delivery_cd", String::class.java),
        deliveryDtime = this.get("delivery_dtime", LocalDateTime::class.java),
        deliverer = this.get("deliverer", String::class.java),
        creator = this.get("creator", String::class.java)!!,
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!,
        updater = this.get("updater", String::class.java)!!,
        updateDtime = this.get("update_dtime", LocalDateTime::class.java)!!
    )
}
