package com.idrsys.ailis.req.application.dto.query

import java.time.LocalDate
import java.time.LocalDateTime

data class BarcodeItemInfo(
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val spcmNo: Int,
    val spcmCd: String,
    val spcmNm: String?,
    val patNm: String?,
    val hospChartNo: String?,
    val custCd: String?,
    val directAcctCd: String?,
    val directAcctBar: String?,
)

data class SpcmInfo(
    val spcmId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val spcmNo: Int,
    val parentTstReqSpcmId: String?,
    val spcmCd: String,
    val spcmStatCd: String,
    val spcmMemo: String?,
    val spcmTakeDt: LocalDate?,
    val spcmStrgDtime: LocalDateTime?,
    val removeYn: Boolean,
    val rackCd: String?,
    val rackPositRow: Int?,
    val rackPositCol: Int?,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)
