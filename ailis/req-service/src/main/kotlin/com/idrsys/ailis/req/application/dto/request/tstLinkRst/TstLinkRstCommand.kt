package com.idrsys.ailis.req.application.dto.request.tstLinkRst

import java.time.LocalDate

data class TstLinkRstSaveCommand(
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val url: String,
    val fileNm: String?,
    val fileExt: String?,
    val fileSize: Long?,
    val creator: String
)
