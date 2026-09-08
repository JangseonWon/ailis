package com.idrsys.ailis.req.application.dto.request.tstAmend

import java.time.LocalDate

data class TstAmendSearchParam(
    val startDt: LocalDate? = null,
    val endDt: LocalDate? = null,
    val amendStatCd: String? = null,
    val custCd: String? = null,
    val tstReqDtNo: String? = null,
)
