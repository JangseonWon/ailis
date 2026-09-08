package com.idrsys.ailis.req.application.dto.request.tstLinkRst

import java.time.LocalDate

data class TstLinkRstSearchParam(
    val tstReqDt: LocalDate? = null,
    val tstReqNo: Long? = null,
    val tstCd: String? = null
)
