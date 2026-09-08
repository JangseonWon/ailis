package com.idrsys.ailis.req.application.dto.query

import java.time.LocalDate
import java.time.LocalDateTime

data class ExternalRequestListInfo(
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
    val rawReqBody: String?,
    val rgstCd: String,
    val rgstNm: String? = null,
    val patGenderNm: String? = null,
)

/**
 * rbs_patient + rbs_tst_item 조인 결과 (stg 미존재 시 fallback 조회용)
 */
data class PatientTstItemForStgInfo(
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val directAcctCd: String,
    val custCd: String?,
    val directAcctBar: String?,
    val patNm: String?,
    val hospChartNo: String?,
    val patGenderCd: String?,
    val patAge: Int?,
    val patBday: LocalDate?,
    val mediSbjtNm: String?,
    val drNm: String?,
    val sikRoom: String?,
    val memo: String?,
    val spcmTakeDt: LocalDateTime?,
    val tstCd: String,
    val spcmCd: String?,
)
