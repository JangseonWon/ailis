package com.idrsys.ailis.base.application.dto.response

import java.time.LocalDateTime

data class BatchRunResultInsertResponse(
    val batchJobRunId: Long,
    val batchJobId: Long,
    val batchStatCd: String,
    val startDtime: LocalDateTime?,
    val endDtime: LocalDateTime?,
    val procCnt: Int?,
    val batchRunRslt: String?,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
)
