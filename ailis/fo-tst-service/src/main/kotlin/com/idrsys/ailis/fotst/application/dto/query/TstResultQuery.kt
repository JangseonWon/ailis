package com.idrsys.ailis.fotst.application.dto.query

import java.time.LocalDate
import java.time.LocalDateTime

data class TstResultListInfo(
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val patNm: String?,
    val patBday: LocalDate?,
    val patGenderCd: String?,
    val hospChartNo: String?,
    val mediSbjtNm: String?,
    val tstReqStatCd: String?,
    val deliveryYn: Boolean?,
)

data class TstResultPatientDetail(
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val patNm: String?,
    val patBday: LocalDate?,
    val hospChartNo: String?,
    val mediSbjtNm: String?,
    val drNm: String?,
    val custCd: String,
    val midReportDtime: LocalDateTime?,
    val finalReportDtime: LocalDateTime?,
)

data class TstResultMasterItem(
    val tstCd: String,
    val tstNm: String,
    val atchGrupId: String?,
)

data class TstResultSubRstItem(
    val tstSubCd: String,
    val tstRst: String?,
    val beforeTstYn: Boolean?,
    val beforeTstDt: LocalDate?,
    val beforeTstRst: String?,
)

data class TstResultCsvItem(
    val tstReqDt: LocalDate,
    val hospChartNo: String?,
    val memo: String?,
    val patNm: String?,
    val tstCd: String,
    val custCd: String?,
    val tstNm: String,
    val tstRst: String?,
)

data class TstResultTstItemOption(
    val tstCd: String,
    val tstNm: String,
)

data class FileNmPatternRecord(
    val pattern: String?,
    val singleZipPattern: String?,
    val batchZipPattern: String?,
)
