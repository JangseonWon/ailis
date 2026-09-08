package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.batchjob.BatchRunResultInsertCommand
import com.idrsys.ailis.base.application.dto.request.batchjob.BatchRunResultUpdateCommand
import com.idrsys.ailis.base.application.dto.request.batchjob.RunBatchJobCommand
import com.idrsys.ailis.base.domain.model.BatchRunResult

interface BatchRunResultUseCase {
    suspend fun registerBatchRunResult(command: BatchRunResultInsertCommand): BatchRunResult
    suspend fun updateBatchRunResult(batchJobRunId: Long, command: BatchRunResultUpdateCommand): BatchRunResult
    suspend fun makeRunCommandByRunResult(jobRunId: Long, reqUser: String): RunBatchJobCommand
}
