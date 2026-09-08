package com.idrsys.ailis.req.application.dto.response

import com.idrsys.ailis.req.application.dto.query.TstResampleInfo
import java.time.LocalDate
import java.time.LocalDateTime

/**
 * 리샘플 요청 응답 (inner API)
 */
data class TstResampleResponse(
    val tstResampleId: String,
    val tstReqDt: LocalDate,
    val tstReqNo: Long,
    val tstCd: String,
    val resampleCd: String,
    val memo: String?,
    val resampleReqDtime: LocalDateTime,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)

fun TstResampleInfo.toResponse() = TstResampleResponse(
    tstResampleId = tstResampleId,
    tstReqDt = tstReqDt,
    tstReqNo = tstReqNo,
    tstCd = tstCd,
    resampleCd = resampleCd,
    memo = memo,
    resampleReqDtime = resampleReqDtime,
    creator = creator,
    createDtime = createDtime,
    updater = updater,
    updateDtime = updateDtime
)
