package com.idrsys.ailis.base.application.dto.request.batchjob

import com.idrsys.event.kafka.producer.VersionDto
import java.time.LocalDateTime

data class BatchRunResultInsertCommand(
    val batchJobId: Long,
    val batchStatCd: String,
    val startDtime: LocalDateTime,
    val execParams: Map<String, Any>?,
    val creator: String
)

data class BatchRunResultUpdateCommand(
    val batchStatCd: String,
    val endDtime: LocalDateTime,
    val procCnt: Int? = null,
    val batchRunRslt: String? = null,
    val updater: String
)

data class RunBatchJobCommand(
    val batchJobId: Long,
    val jobId: String,
    val orgBatchJobRunId: Long?,
    val orgExecParams: Map<String, Any> = emptyMap(),
    val executor: String
) : VersionDto {
    override fun getVersion(): String = "1.0"
}

data class BatchJobCancelEvent(
    val batchJobId: Long
) : VersionDto {
    override fun getVersion(): String = "1.0"
}

data class BatchJobRunCommand(
    val execParams: Map<String, String> = emptyMap()
)
