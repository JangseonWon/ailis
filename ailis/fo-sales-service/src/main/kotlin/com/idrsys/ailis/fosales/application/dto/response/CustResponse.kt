package com.idrsys.ailis.fosales.application.dto.response

import java.time.LocalDateTime

data class CustResponse(
    val custMstId: String,
    val custCd: String,
    val custNm: String,
    val telNo: String?,
    val zipcd: String?,
    val addr1: String?,
    val addr2: String?,
    val createDtime: LocalDateTime,
)
