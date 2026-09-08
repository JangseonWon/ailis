package com.idrsys.ailis.fotst.application.dto.response

import java.time.LocalDate

data class TstRequestSaveResponse(
    val patientId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long
)
