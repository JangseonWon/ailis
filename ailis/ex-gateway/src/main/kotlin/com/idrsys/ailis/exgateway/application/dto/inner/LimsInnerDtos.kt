package com.idrsys.ailis.exgateway.application.dto.inner

import java.time.LocalDate
import java.time.LocalDateTime

// ex-gateway → req-service inner API 통신용 DTO

data class LimsReportUpsertCommand(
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

data class LimsReportAttachmentPatchCommand(
    val atchGrupId: String,
    val updater: String
)

data class LimsReportResultTextPatchCommand(
    val rstShort: String?,
    val rstTxt: String?,
    val updater: String
)

data class LimsStatusUpdateCommand(
    val statusCd: String,
    val updater: String
)

data class LimsTatUpdateCommand(
    val tat: LocalDate,
    val updater: String
)

/** 리샘플(검체 재채취) 요청 upsert → req-service PUT /api/inner/rbs/tst-resamples/{tstReqDtNo}/{tstCd} */
data class LimsResampleUpsertCommand(
    val resampleCd: String,
    val resampleReqDtime: LocalDateTime? = null,
    val memo: String? = null,
    val updater: String
)

data class LimsInnerSubResult(
    val tstSubCd: String,
    val tstRst: String?
)

// req-service inner API 응답 DTO
data class LimsInnerReportResponse(
    val tstReportId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val transmissionId: String?,
    val memo: String?,
    val limsRcvDtime: LocalDateTime?,
    val rstShort: String?,
    val rstTxt: String?,
    val atchGrupId: String?,
    val rstUrl: String?,
    val deliveryYn: Boolean,
    val deliveryCd: String?,
    val deliveryDtime: LocalDateTime?,
    val deliverer: String?,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime,
    val subResults: List<LimsInnerSubResult>? = null
)

data class LimsReportReplaceCommand(
    val transmissionId: String,
    val atchGrupId: String,
    val updater: String
)

data class LimsInnerStatusResponse(
    val tstReqStatCd: String?,
    val closingCd: String? = null
)

data class RefItemInnerResponse(
    val refCd: String,
    val refNm: String,
    val refCont: String
)

data class CustTstReqNoInnerResponse(
    val custTstReqNo: String?,
    val custTstCd: String?,
    val custCd: String? = null
)

// LIMS validation upsert 용
data class RefItemUpsertInnerCommand(
    val items: List<RefItemUpsertInnerItem>,
    val updater: String
)

data class RefItemUpsertInnerItem(
    val refCd: String,
    val refCont: String
)

data class RefItemUpsertInnerResponse(
    val inserted: Int,
    val updated: Int
)
