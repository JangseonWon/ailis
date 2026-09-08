package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.batchjob.BatchJobInfoCreateCommand
import com.idrsys.ailis.base.application.dto.request.batchjob.BatchJobInfoSearchParam
import com.idrsys.ailis.base.application.dto.request.batchjob.BatchJobInfoUpdateCommand
import com.idrsys.ailis.base.application.dto.request.batchjob.BatchJobRunCommand
import com.idrsys.ailis.base.application.dto.request.batchjob.BatchRunResultSearchParam
import com.idrsys.ailis.base.application.dto.response.BatchJobInfoResponse
import com.idrsys.ailis.base.application.dto.response.BatchRunResultResponse
import com.idrsys.ailis.base.application.dto.response.ScheduledBatchJobResponse
import com.idrsys.ailis.base.domain.model.BatchJobInfo
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface BatchJobInfoUseCase {
    suspend fun getBatchJobInfo(batchJobId: Long): BatchJobInfoResponse?

    suspend fun searchBatchJobInfosPaged(searchParam: BatchJobInfoSearchParam, pageable: Pageable): Page<BatchJobInfoResponse>

    suspend fun searchBatchJobInfos(searchParam: BatchJobInfoSearchParam): Flow<BatchJobInfoResponse>

    suspend fun getActiveScheduledBatchJobs(): Flow<ScheduledBatchJobResponse>

    suspend fun searchBatchJobResultsPaged(param: BatchRunResultSearchParam, pageable: Pageable): Page<BatchRunResultResponse>

    suspend fun createBatchJobInfo(command: BatchJobInfoCreateCommand, creator: String): BatchJobInfo

    suspend fun updateBatchJobInfo(jobId: Long, command: BatchJobInfoUpdateCommand, updater: String): BatchJobInfo

    suspend fun runBatchJob(jobId: Long, command: BatchJobRunCommand, executor: String)
}
