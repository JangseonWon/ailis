package com.idrsys.ailis.req.application.dto.payload

import java.time.LocalDate
import java.time.LocalDateTime

data class SaveExternalRequestWrapper(
    val userId: String,
    val type: String,
    val rawRequest: Any,
    val requestCommand: ExternalRequestCommand,
    val extensions: List<Extensions>? = emptyList()
)

data class SaveRequestByExternalRequestId(
    val apiRequestIds: List<String>,
)

data class ExternalRequestCommand(
    val apiReqStgId: String?,
    val directAcctCd: String?,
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
    val hospChartNo: String,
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
    val spcmTakeDt: LocalDate?,
    val registDtime: LocalDateTime?,
    val createDtime: LocalDateTime?,
    val rgstCd: String,
    val labsPrice: Long?,
    val genomePrice: Long?,
    val rawRequest: Any? = null
)

data class Extensions(
    val refCd: String?,
    val refCont: String?
)