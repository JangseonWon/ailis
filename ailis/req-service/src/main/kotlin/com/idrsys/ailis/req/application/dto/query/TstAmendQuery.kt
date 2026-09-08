package com.idrsys.ailis.req.application.dto.query

import java.time.LocalDate
import java.time.LocalDateTime

data class TstAmendInfo(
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
    val notiRequestedYn: Boolean,
    val confirmUser: String?,
    val confirmDtime: LocalDateTime?,
    val confirmMemo: String?,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime,
)
