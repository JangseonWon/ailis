package com.idrsys.ailis.exgateway.application.dto.inner

import java.time.LocalDateTime

data class ExtApiLogSaveCommand(
    val logId: String,
    val ifType: String,
    val reqDtime: LocalDateTime,
    val httpMethod: String,
    val reqPath: String,
    val tstReqDtNo: String?,
    val tstCd: String?,
    val reqBody: String?,
    val resStatus: Int,
    val resBody: String?,
    val durationMs: Long,
    val custCd: String?,
    val traceId: String
)
