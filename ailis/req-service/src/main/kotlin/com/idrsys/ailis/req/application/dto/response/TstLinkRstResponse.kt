package com.idrsys.ailis.req.application.dto.response

import java.time.LocalDate
import java.time.LocalDateTime

data class TstLinkRstResponse(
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
