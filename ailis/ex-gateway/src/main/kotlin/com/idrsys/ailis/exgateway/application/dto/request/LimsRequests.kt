package com.idrsys.ailis.exgateway.application.dto.request

import java.time.LocalDate
import java.time.LocalDateTime

data class LimsResultTextCommand(
    val rstShort: String?,
    val rstTxt: String?,
    val urls: List<String>? = null,
    val geneResults: List<GeneRstItem>? = null,
    val subResults: List<TstSubRstItem>? = null
)

data class TstSubRstItem(
    val tstSubCd: String,
    val tstRst: String?
)

data class GeneRstItem(
    val rstData: Map<String, String?>
)

data class LimsStatusChangeCommand(
    val statusCd: String
)
data class LimsTatChangeCommand(
    val tat: LocalDate
)

data class LimsValidationUpsertCommand(
    val items: List<LimsValidationItem>
)

data class LimsValidationItem(
    val refCd: String,
    val refCont: String
)

/**
 * 리샘플(검체 재채취) 요청 (LIMS → ex-gateway)
 * @property resampleCd       리샘플 사유코드. ARIS 공통코드 RSMP 카테고리 값 (RSMP_LFI, RSMP_QCA, RSMP_QCM, RSMP_VT, RSMP_QCI, RSMP_GZ, RSMP_DF)
 * @property resampleReqDtime LIMS가 리샘플을 결정한 일시. 생략하면 ARIS 수신 시각으로 기록한다
 * @property memo             메모 (선택, 최대 500자). 값이 오면 덮어쓰고, 없거나 공백이면 기존 메모를 유지한다
 */
data class LimsResampleCommand(
    val resampleCd: String,
    val resampleReqDtime: LocalDateTime? = null,
    val memo: String? = null
)

