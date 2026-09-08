package com.idrsys.ailis.req.application.dto.query

import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 엑셀 업로드 행별 처리 상태 정보
 */
data class ExcelReqInfoRowInfo(
    val excelReqInfoId: String,
    val tstReqDt: LocalDate,
    val rowNo: Int,
    val procStatCd: String,
    val errMsg: String?,
    val tstReqNo: String?,
    val payload: String,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime,
    val excelInfoId: String
)
