package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.query.SpcmInfo
import io.r2dbc.spi.Row
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Maps a [Row] to a [SpcmInfo] object.
 */
internal fun Row.toSpcmInfo(): SpcmInfo {
    return SpcmInfo(
        spcmId = this.get("spcm_id", String::class.java)!!,
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        tstReqNo = this.get("tst_req_no", Long::class.java)!!,
        spcmNo = this.get("spcm_no", Int::class.java)!!,
        parentTstReqSpcmId = this.get("parent_tst_req_spcm_id", String::class.java),
        spcmCd = this.get("spcm_cd", String::class.java)!!,
        spcmStatCd = this.get("spcm_stat_cd", String::class.java)!!,
        spcmMemo = this.get("spcm_memo", String::class.java),
        spcmTakeDt = this.get("spcm_take_dt", LocalDate::class.java),
        spcmStrgDtime = this.get("spcm_strg_dtime", LocalDateTime::class.java),
        removeYn = this.get("remove_yn", Boolean::class.java)!!,
        rackCd = this.get("rack_cd", String::class.java),
        rackPositRow = this.get("rack_posit_row", Int::class.javaObjectType),
        rackPositCol = this.get("rack_posit_col", Int::class.javaObjectType),
        creator = this.get("creator", String::class.java)!!,
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!,
        updater = this.get("updater", String::class.java)!!,
        updateDtime = this.get("update_dtime", LocalDateTime::class.java)!!
    )
}
