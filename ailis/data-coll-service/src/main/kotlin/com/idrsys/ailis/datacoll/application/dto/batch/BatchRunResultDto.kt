package com.idrsys.ailis.datacoll.application.dto.batch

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

data class BatchRunResultUpdateResponse(
    val batchJobRunId: Long,
    val batchJobId: Long,
    val batchStatCd: String,
    val startDtime: LocalDateTime?,
    val endDtime: LocalDateTime?,
    val procCnt: Int?,
    val creator: String,
    val createDtime: LocalDateTime,
    val updater: String,
    val updateDtime: LocalDateTime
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
