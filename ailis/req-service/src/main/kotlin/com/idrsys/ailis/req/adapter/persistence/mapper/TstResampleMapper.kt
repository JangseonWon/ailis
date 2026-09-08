package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.query.TstResampleInfo
import io.r2dbc.spi.Row
import java.time.LocalDate
import java.time.LocalDateTime

internal fun Row.toTstResampleInfo(): TstResampleInfo {
    return TstResampleInfo(
        tstResampleId = this.get("tst_resample_id", String::class.java)!!,
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", Long::class.java)!!,
        tstCd = this.get("tst_cd", String::class.java)!!,
        resampleCd = this.get("resample_cd", String::class.java)!!,
        memo = this.get("memo", String::class.java),
        resampleReqDtime = this.get("resample_req_dtime", LocalDateTime::class.java)!!,
        creator = this.get("creator", String::class.java)!!,
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!,
        updater = this.get("updater", String::class.java)!!,
        updateDtime = this.get("update_dtime", LocalDateTime::class.java)!!
    )
}
