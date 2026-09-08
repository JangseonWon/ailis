package com.idrsys.ailis.req.adapter.persistence.mapper

import com.idrsys.ailis.req.application.dto.query.ExcelReqInfoRowInfo
import io.r2dbc.spi.Row
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * Maps a [Row] to [ExcelReqInfoRowInfo]
 */
internal fun Row.toExcelReqInfoRowInfo(): ExcelReqInfoRowInfo {
    return ExcelReqInfoRowInfo(
        excelReqInfoId = this.get("excel_req_info_id", String::class.java)!!,
        tstReqDt = this.get("tst_req_dt", LocalDate::class.java)!!,
        rowNo = this.get("row_no", Integer::class.java)!!.toInt(),
        procStatCd = this.get("proc_stat_cd", String::class.java)!!,
        errMsg = this.get("err_msg", String::class.java),
        tstReqNo = this.get("tst_req_no", String::class.java),
        payload = this.get("payload", String::class.java)!!,
        creator = this.get("creator", String::class.java)!!,
        createDtime = this.get("create_dtime", LocalDateTime::class.java)!!,
        updater = this.get("updater", String::class.java)!!,
        updateDtime = this.get("update_dtime", LocalDateTime::class.java)!!,
        excelInfoId = this.get("excel_info_id", String::class.java)!!
    )
}
