package com.idrsys.ailis.req.application.dto.response

import java.time.LocalDate
import java.time.LocalDateTime

data class TstAmendListResponse(
    val amendId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val custCd: String,
    val custTstReqNo: String,
    val custTstCd: String,
    val amendStatCd: String,
    val rejectReasonCd: String?,
    val itemDiffSummary: String?,
    val confirmUser: String?,
    val confirmDtime: LocalDateTime?,
    val createDtime: LocalDateTime,
)

data class TstAmendDetailResponse(
    val amendId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val custCd: String,
    val custTstReqNo: String,
    val custTstCd: String,
    val amendStatCd: String,
    val rejectReasonCd: String?,
    val diffSignature: String?,
    val contentSignature: String?,
    val patchPayload: String,
    val itemDiffSummary: String?,
    val confirmUser: String?,
    val confirmDtime: LocalDateTime?,
    val confirmMemo: String?,
    val createDtime: LocalDateTime,
    val updateDtime: LocalDateTime,
)

/**
 * processClosedAmend worker가 반환하는 알림 액션.
 * null이면 알림 불필요 (SKIP/UPSERT).
 * non-null이면 orchestrator가 커밋 후 best-effort 발송.
 */
data class NotiAction(
    val amendId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val custCd: String,
    val amendStatCd: String,
    val message: String,
)
