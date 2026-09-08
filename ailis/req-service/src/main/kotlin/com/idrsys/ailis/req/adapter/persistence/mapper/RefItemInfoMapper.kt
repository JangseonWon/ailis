package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.query.RefItemInfo
import io.r2dbc.spi.Row
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Maps a [Row] to a [RefItemInfo] object.
 */
internal fun Row.toRefItemInfo(): RefItemInfo {
    return RefItemInfo(
        refItemId = this.get("ref_item_id", String::class.java)!!,
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", Long::class.java)!!,
        refCd = this.get("ref_cd", String::class.java)!!,
        refNm = this.get("ref_nm", String::class.java)!!,
        refCont = this.get("ref_cont", String::class.java)!!,
        creator = this.get("creator", String::class.java)!!,
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!,
        updater = this.get("updater", String::class.java)!!,
        updateDtime = this.get("update_dtime", LocalDateTime::class.java)!!
    )
}