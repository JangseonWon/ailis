package com.idrsys.ailis.datacoll.adapter.batch

import com.idrsys.ailis.datacoll.adapter.external.BaseServiceClient
import com.idrsys.ailis.datacoll.application.dto.batch.BatchRunResultInsertCommand
import com.idrsys.ailis.datacoll.application.dto.batch.BatchRunResultUpdateCommand
import com.idrsys.common.batch.executor.BatchResultRecorder
import com.idrsys.common.batch.model.BatchRunCompletion
import com.idrsys.common.batch.model.BatchRunContext
import com.idrsys.common.batch.model.BatchRunStart
import com.idrsys.common.batch.model.JobExecStatistics
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Component

/**
 * BatchResultRecorder implementation that delegates to base-service
 *
 * ko-batch-lib의 domain model을 base-service API의 DTO로 변환하여 배치 실행 결과를 기록합니다.
 *
 * ## 책임:
 * - BatchRunStart → BatchRunResultInsertCommand 변환
 * - BatchRunCompletion → BatchRunResultUpdateCommand 변환
 * - BatchStatusCode.code → String 변환
 * - base-service API 호출
 */
@Component
class BaseServiceBatchResultRecorder(
    private val baseServiceClient: BaseServiceClient
) : BatchResultRecorder {

    private val log = KotlinLogging.logger {}

    override suspend fun recordStart(start: BatchRunStart): BatchRunContext {
        log.debug { "Recording batch start: jobId=${start.batchJobId}" }

        val response = baseServiceClient.registerBatchRunResult(
            BatchRunResultInsertCommand(
                batchJobId = start.batchJobId,
                batchStatCd = start.batchStatus.code,  // enum → String
                startDtime = start.startTime,
                execParams = start.executionParams,
                creator = start.creator
            )
        )

        return BatchRunContext(
            batchJobRunId = response.batchJobRunId,
            batchJobId = response.batchJobId,
            startTime = response.startDtime ?: start.startTime
        )
    }

    override suspend fun recordSuccess(
        context: BatchRunContext,
        completion: BatchRunCompletion,
        statistics: JobExecStatistics
    ) {
        log.debug { "Recording batch success: runId=${context.batchJobRunId}" }

        baseServiceClient.updateBatchRunResult(
            batchJobRunId = context.batchJobRunId,
            command = BatchRunResultUpdateCommand(
                batchStatCd = completion.batchStatus.code,  // enum → String
                endDtime = completion.endTime,
                procCnt = completion.processedCount,
                batchRunRslt = completion.resultMessage,
                updater = completion.updater
            )
        )
    }

    override suspend fun recordFailure(
        context: BatchRunContext?,
        completion: BatchRunCompletion,
        error: Throwable
    ) {
        if (context == null) {
            log.warn { "Cannot record failure - batch run context is null" }
            return
        }

        log.debug { "Recording batch failure: runId=${context.batchJobRunId}" }

        try {
            baseServiceClient.updateBatchRunResult(
                batchJobRunId = context.batchJobRunId,
                command = BatchRunResultUpdateCommand(
                    batchStatCd = completion.batchStatus.code,  // enum → String
                    endDtime = completion.endTime,
                    procCnt = completion.processedCount,
                    batchRunRslt = completion.resultMessage,
                    updater = completion.updater
                )
            )
        } catch (e: Exception) {
            log.error(e) { "Failed to record batch failure: runId=${context.batchJobRunId}" }
            // Don't throw - original error is more important
        }
    }
}
