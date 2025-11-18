package com.idrsys.ailis.base.application.dto.response

import java.time.LocalDateTime

data class BatchRunResultResponse (
    val batchJobRunId: Long,
    val batchJobId: Long,
    val jobName: String? = null,
    val bzDivCd: String? = null,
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