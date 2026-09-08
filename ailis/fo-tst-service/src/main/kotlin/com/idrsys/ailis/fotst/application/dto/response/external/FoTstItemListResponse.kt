package com.idrsys.ailis.fotst.application.dto.response.external

import java.time.LocalDate

data class FoTstItemListResponse(
    val tstItemId: String,
    val patientId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val tstNm: String?,
    val spcmCd: String?,
    val spcmNm: String?,
    val awbCom: String?,
    val awbNo: String?,
    val patNm: String?,
    val patBday: LocalDate?,
    val tstReqStatCd: String?,
    val directAcctCd: String?,
    val custCd: String?,
)
