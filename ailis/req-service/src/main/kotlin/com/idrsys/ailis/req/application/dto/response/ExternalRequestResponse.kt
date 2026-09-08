package com.idrsys.ailis.req.application.dto.response

import java.time.LocalDate
import java.time.LocalDateTime

data class CustTstReqNoResponse(
    val custTstReqNo: String?,
    val custTstCd: String?,
    val custCd: String? = null
)

data class ExternalRequestResponse(
    val apiReqStgId: String,
    val directAcctCd: String,
    val directAcctNm: String?,
    val custCd: String,
    val custNm: String,
    val bizrno: String?,
    val careInstNo: String?,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val custTstReqNo: String,
    val custTstReqNoShort: String?,
    val patNm: String,
    val hospChartNo: String?,
    val mediSbjtNm: String?,
    val sikRoom: String?,
    val drNm: String?,
    val memo: String?,
    val patGenderCd: String?,
    val patAge: Int?,
    val patBday: LocalDate?,
    val tstCd: String,
    val custTstCd: String,
    val spcmCd: String,
    val spcmNm: String?,
    val spcmTakeDt: LocalDate?,
    val registDtime: LocalDateTime?,
    val createDtime: LocalDateTime,
    val rgstCd: String,
    val rgstNm: String? = null,
    val patGenderNm: String? = null,
    val rawRequest: Any? = null
)