package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.query.TstLinkRstInfo
import io.r2dbc.spi.Row
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Maps a [Row] to a [TstLinkRstInfo] object.
 */
internal fun Row.toTstLinkRstInfo(): TstLinkRstInfo {
    return TstLinkRstInfo(
        tstLinkRstId = this.get("tst_link_rst_id", String::class.java)!!,
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", Long::class.java)!!,
        tstCd = this.get("tst_cd", String::class.java)!!,
        url = this.get("url", String::class.java)!!,
        creator = this.get("creator", String::class.java)!!,
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!,
        updater = this.get("updater", String::class.java)!!,
        updateDtime = this.get("update_dtime", LocalDateTime::class.java)!!,
        fileNm = this.get("file_nm", String::class.java),
        fileExt = this.get("file_ext", String::class.java),
        fileSize = this.get("file_size", java.lang.Long::class.java)?.toLong()
    )
}
