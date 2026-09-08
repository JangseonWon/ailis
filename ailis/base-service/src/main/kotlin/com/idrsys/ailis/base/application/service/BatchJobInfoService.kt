package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.batchjob.BatchJobCancelEvent
import com.idrsys.ailis.base.application.dto.request.batchjob.BatchJobInfoCreateCommand
import com.idrsys.ailis.base.application.dto.request.batchjob.BatchJobInfoSearchParam
import com.idrsys.ailis.base.application.dto.request.batchjob.BatchJobInfoUpdateCommand
import com.idrsys.ailis.base.application.dto.request.batchjob.BatchJobRunCommand
import com.idrsys.ailis.base.application.dto.request.batchjob.BatchRunResultSearchParam
import com.idrsys.ailis.base.application.dto.request.batchjob.RunBatchJobCommand
import com.idrsys.ailis.base.application.dto.response.BatchJobInfoResponse
import com.idrsys.ailis.base.application.dto.response.BatchRunResultResponse
import com.idrsys.ailis.base.application.dto.response.ScheduledBatchJobResponse
import com.idrsys.ailis.base.application.required.repository.BatchJobInfoRepository
import com.idrsys.ailis.base.application.required.repository.SysCodeCustomRepository
import com.idrsys.ailis.base.application.usecase.BatchJobInfoUseCase
import com.idrsys.ailis.base.domain.model.BatchJobInfo
import com.idrsys.ailis.base.shared.exception.NotFoundException
import com.idrsys.ailis.base.shared.mapper.BatchJobInfoMapper
import com.idrsys.event.kafka.producer.ReactiveEventProducer
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = false)
class BatchJobInfoService(
    private val batchJobInfoRepository: BatchJobInfoRepository,
    private val batchJobInfoMapper: BatchJobInfoMapper,
    private val sysCodeCustomRepository: SysCodeCustomRepository,
) : BatchJobInfoUseCase {
    private val log = KotlinLogging.logger {}

    private suspend fun fetchBatchTypeCodeNames(): Map<String, String> =
        sysCodeCustomRepository.findByCateCds(listOf("BT")).associate { it.cd to it.cdNm }

    @Transactional(readOnly = true)
    override suspend fun getBatchJobInfo(batchJobId: Long): BatchJobInfoResponse? {
        val codeNames = fetchBatchTypeCodeNames()
        return batchJobInfoRepository.findById(batchJobId)?.let { batchJobInfo ->
            batchJobInfoMapper.toResponse(batchJobInfo)
                .copy(batchTypeCdNm = codeNames[batchJobInfo.batchTypeCd])
        }
    }

    @Transactional(readOnly = true)
    override suspend fun searchBatchJobInfosPaged(searchParam: BatchJobInfoSearchParam, pageable: Pageable): Page<BatchJobInfoResponse> {
        val pagedResult = batchJobInfoRepository.searchBatchJobInfosPaged(searchParam, pageable)
        val codeNames = fetchBatchTypeCodeNames()
        return pagedResult.map { batchJobInfo ->
            batchJobInfoMapper.toResponse(batchJobInfo)
                .copy(batchTypeCdNm = codeNames[batchJobInfo.batchTypeCd])
        }
    }

    @Transactional(readOnly = true)
    override suspend fun searchBatchJobResultsPaged(param: BatchRunResultSearchParam, pageable: Pageable): Page<BatchRunResultResponse> {
        val pagedResult: Page<BatchRunResultResponse> = batchJobInfoRepository.searchBatchRunResultsPaged(param, pageable)
        return pagedResult // No further mapping needed here as repository now returns DTO
    }

    @Transactional(readOnly = true)
    override suspend fun searchBatchJobInfos(searchParam: BatchJobInfoSearchParam): Flow<BatchJobInfoResponse> {
        val codeNames = fetchBatchTypeCodeNames()
        return batchJobInfoRepository.searchBatchJobInfos(searchParam)
            .map { batchJobInfo ->
                batchJobInfoMapper.toResponse(batchJobInfo)
                    .copy(batchTypeCdNm = codeNames[batchJobInfo.batchTypeCd])
            }
    }

    @Transactional(readOnly = true)
    override suspend fun getActiveScheduledBatchJobs(): Flow<ScheduledBatchJobResponse> {
        val searchParam = BatchJobInfoSearchParam(
            useYn = true,
            batchTypeCd = "BT_SC"
        )
        return batchJobInfoRepository.searchBatchJobInfos(searchParam)
            .map { batchJobInfo ->
                batchJobInfoMapper.toScheduledResponse(batchJobInfo)
            }
    }

    override suspend fun createBatchJobInfo(command: BatchJobInfoCreateCommand, creator: String): BatchJobInfo {
        val batchJobInfo = batchJobInfoMapper.toDomain(command, creator, LocalDateTime.now()).apply { setAsNew() }
        return batchJobInfoRepository.save(batchJobInfo).also {
            log.debug { "BatchJobInfo created: ${it.batchJobId}, ${it.batchJobNm}" }
        }
    }

    override suspend fun updateBatchJobInfo(jobId: Long, command: BatchJobInfoUpdateCommand, updater: String): BatchJobInfo {
        val batchJob = batchJobInfoRepository.findById(jobId) ?: throw NotFoundException(jobId.toString())
        batchJob.update(command, updater)
        val updatedBatchJob = batchJobInfoRepository.save(batchJob)

        // Publish schedule/cancel event to data-coll-service
        val isScheduled = updatedBatchJob.batchTypeCd == "BT_SC"
        try {
            if (command.useYn && isScheduled && !updatedBatchJob.runSche.isNullOrBlank() && !updatedBatchJob.jobId.isNullOrBlank()) {
                val schedulePayload = ScheduledBatchJobResponse(
                    batchJobId = updatedBatchJob.batchJobId!!,
                    batchJobNm = updatedBatchJob.batchJobNm,
                    jobId = updatedBatchJob.jobId!!,
                    runSche = updatedBatchJob.runSche!!,
                    picId = updatedBatchJob.picId,
                    dupRunYn = updatedBatchJob.dupRunYn
                )
                ReactiveEventProducer.coPubEvent(ROUTING_KEY_SCHEDULE_REQUESTED, null, schedulePayload)
                log.debug { "Batch schedule event published: batchJobId=${updatedBatchJob.batchJobId}" }
            } else if (!command.useYn) {
                ReactiveEventProducer.coPubEvent(ROUTING_KEY_CANCEL_REQUESTED, null, BatchJobCancelEvent(updatedBatchJob.batchJobId!!))
                log.debug { "Batch cancel event published: batchJobId=${updatedBatchJob.batchJobId}" }
            }
        } catch (e: Exception) {
            log.warn { "Failed to publish batch schedule event: ${e.message}" }
        }

        return updatedBatchJob
    }

    override suspend fun runBatchJob(jobId: Long, command: BatchJobRunCommand, executor: String) {
        val batchJob = batchJobInfoRepository.findById(jobId) ?: throw NotFoundException(jobId.toString())
        val runCommand = RunBatchJobCommand(
            batchJobId = batchJob.batchJobId!!,
            jobId = batchJob.jobId!!,
            orgBatchJobRunId = null,
            orgExecParams = command.execParams,
            executor = executor
        )
        ReactiveEventProducer.coPubEvent(ROUTING_KEY_RUN_REQUESTED, null, runCommand)
        log.debug { "Batch run event published: batchJobId=${batchJob.batchJobId}" }
    }

    companion object {
        private const val ROUTING_KEY_SCHEDULE_REQUESTED = "batch-job.schedule-requested"
        private const val ROUTING_KEY_CANCEL_REQUESTED = "batch-job.cancel-requested"
        private const val ROUTING_KEY_RUN_REQUESTED = "batch-job.run-requested"
    }
}
