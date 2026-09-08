package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.batchjob.BatchRunResultInsertCommand
import com.idrsys.ailis.base.application.dto.request.batchjob.BatchRunResultUpdateCommand
import com.idrsys.ailis.base.application.dto.request.batchjob.RunBatchJobCommand
import com.idrsys.ailis.base.application.required.repository.BatchJobInfoRepository
import com.idrsys.ailis.base.application.required.repository.BatchRunResultRepository
import com.idrsys.ailis.base.application.usecase.BatchRunResultUseCase
import com.idrsys.ailis.base.domain.model.BatchRunResult
import com.idrsys.ailis.base.shared.exception.NotFoundException
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = false)
class BatchRunResultService(
    private val batchRunResultRepository: BatchRunResultRepository,
    private val batchJobInfoRepository: BatchJobInfoRepository
) : BatchRunResultUseCase {

    private val log = KotlinLogging.logger {}

    override suspend fun registerBatchRunResult(command: BatchRunResultInsertCommand): BatchRunResult {
        val newBatchRunResult = BatchRunResult(
            batchJobRunId = null,
            batchJobId = command.batchJobId,
            batchStatCd = command.batchStatCd,
            execParams = command.execParams,
            startDtime = command.startDtime,
            endDtime = null,
            procCnt = null,
            batchRunRslt = null,
            creator = command.creator,
            createDtime = LocalDateTime.now(),
            updater = command.creator,
            updateDtime = LocalDateTime.now()
        ).apply { setAsNew() }

        return batchRunResultRepository.save(newBatchRunResult).also {
            log.debug { "BatchRunResult registered: batchJobId=${it.batchJobId}, runId=${it.batchJobRunId}, status=${it.batchStatCd}" }
        }
    }

    override suspend fun updateBatchRunResult(
        batchJobRunId: Long,
        command: BatchRunResultUpdateCommand
    ): BatchRunResult {
        val batchRunResult = batchRunResultRepository.findById(batchJobRunId)
            ?: throw NotFoundException("BatchRunResult: $batchJobRunId")

        batchRunResult.updateToComplete(
            batchStatCd = command.batchStatCd,
            endDtime = command.endDtime,
            procCnt = command.procCnt,
            batchRunRslt = command.batchRunRslt,
            updater = command.updater
        )

        return batchRunResultRepository.save(batchRunResult).also {
            log.debug { "BatchRunResult updated: runId=${it.batchJobRunId}, status=${it.batchStatCd}" }
        }
    }

    override suspend fun makeRunCommandByRunResult(jobRunId: Long, reqUser: String): RunBatchJobCommand {
        val batchRunResult = batchRunResultRepository.findById(jobRunId) ?: throw NotFoundException("BatchRunResult: $jobRunId")
        return batchJobInfoRepository.findById(batchRunResult.batchJobId)?.let {
            val jobId = requireNotNull(it.jobId) { "Job ID is required[BatchJobId: ${batchRunResult.batchJobId}." }
            RunBatchJobCommand(
                batchJobId = batchRunResult.batchJobId,
                jobId = jobId,
                orgBatchJobRunId = batchRunResult.batchJobRunId,
                orgExecParams = batchRunResult.execParams ?: emptyMap(),
                executor = reqUser
            )
        } ?: throw NotFoundException("BatchJobInfo: ${batchRunResult.batchJobId}")
    }

}
