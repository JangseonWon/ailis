package com.idrsys.ailis.req.application.dto.request.tstReport

import java.time.LocalDate
import java.time.LocalDateTime

data class TstReportUpsertCommand(
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val transmissionId: String? = null,
    val rstShort: String? = null,
    val rstTxt: String? = null,
    val atchGrupId: String? = null,
    val memo: String? = null,
    val limsRcvDtime: LocalDateTime? = null,
    val updater: String,
    val subResults: List<TstSubRstItemCommand>? = null,
    val urls: List<String>? = null,
    val geneResults: List<GeneRstItemCommand>? = null
)

data class TstSubRstItemCommand(
    val tstSubCd: String,
    val tstRst: String?
)

data class GeneRstItemCommand(
    val rstData: Map<String, String?>
)

data class TstReportAttachmentPatchCommand(
    val atchGrupId: String,
    val updater: String
)

data class TstReportResultTextPatchCommand(
    val rstShort: String?,
    val rstTxt: String?,
    val updater: String
)

data class TstItemStatusPatchCommand(
    val statusCd: String,
    val updater: String
)
data class TstItemTatPatchCommand(
    val tat: LocalDate,
    val updater: String
)

data class TstReportReplaceCommand(
    val transmissionId: String,
    val atchGrupId: String,
    val updater: String
)
