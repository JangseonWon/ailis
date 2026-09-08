package com.idrsys.ailis.exgateway.application.dto.inner

import java.time.LocalDate
import java.time.LocalDateTime

data class BiFileLinkSaveCommand(
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val url: String,
    val fileNm: String?,
    val fileExt: String?,
    val fileSize: Long?,
    val creator: String
)

data class TstLinkRstInnerResponse(
    val tstLinkRstId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val url: String,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime,
    val fileNm: String?,
    val fileExt: String?,
    val fileSize: Long?
)
