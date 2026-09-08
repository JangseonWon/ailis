package com.idrsys.ailis.req.application.dto.request.tstRequest

import java.time.LocalDate

data class TstRequestSearchParam(
    val tstReqDt: LocalDate,    // 의뢰일자
    val tstReqNo: Long,         // 의뢰번호
)
