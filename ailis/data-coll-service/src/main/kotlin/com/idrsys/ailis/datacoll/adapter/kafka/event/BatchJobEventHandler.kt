package com.idrsys.ailis.datacoll.adapter.kafka.event

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.datacoll.application.dto.batch.BatchJobInfoDto
import com.idrsys.ailis.datacoll.application.dto.batch.RunBatchJobCommand
import com.idrsys.ailis.datacoll.application.usecase.BatchJobSchedulingUseCase
import com.idrsys.common.batch.executor.BatchJobLockManager
import com.idrsys.common.batch.core.BatchJobContext
import com.idrsys.common.batch.core.BatchJobMetadata
import com.idrsys.common.batch.executor.BatchJobExecutor
import com.idrsys.event.vo.DomainEvent
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Component
import kotlin.jvm.java

@Component
class BatchJobEventHandler(
    private val batchJobExecutor: BatchJobExecutor,
    private val lockManager: BatchJobLockManager,
    private val schedulingUseCase: BatchJobSchedulingUseCase,
    private val mapper: ObjectMapper
) {
    private val log = KotlinLogging.logger { }

    suspend fun onRunBatchJobRequested(ev: DomainEvent) {
        log.info { "Requested run Batch Job: $ev" }
        val runBatchJob = mapper.readValue(ev.body, RunBatchJobCommand::class.java)
        val batchJobId = runBatchJob.batchJobId
        val jobId = runBatchJob.jobId

        // LockManager를 통한 중복 실행 방지
        if (!lockManager.tryLock(batchJobId)) {
            log.warn { "배치 작업 수동 실행 스킵 (이미 실행 중): jobId=$jobId, batchJobId=$batchJobId" }
            return
        }

        try {
            log.info { "배치 작업 수동 실행 시작: jobId=$jobId, batchJobId=$batchJobId" }

            val context = BatchJobContext(
                params = runBatchJob.orgExecParams,
                metadata = BatchJobMetadata(
                    isManualTrigger = true,
                    triggeredBy = runBatchJob.executor,
                    originalRunId = runBatchJob.orgBatchJobRunId
                )
            )
            batchJobExecutor.executeJob(batchJobId, jobId, context)

            log.info { "배치 작업 수동 실행 완료: jobId=$jobId, batchJobId=$batchJobId" }
        } catch (e: Exception) {
            log.error(e) { "배치 작업 수동 실행 실패: jobId=$jobId, batchJobId=$batchJobId" }
            throw e
        } finally {
            lockManager.unlock(batchJobId)
        }
    }

    suspend fun onScheduleRequested(ev: DomainEvent) {
        val batchJobInfo = mapper.readValue(ev.body, BatchJobInfoDto::class.java)
        log.info { "배치 스케줄 등록 요청 수신: batchJobId=${batchJobInfo.batchJobId}, jobId=${batchJobInfo.jobId}" }
        schedulingUseCase.rescheduleJob(batchJobInfo)
        log.info { "배치 스케줄 등록 완료: batchJobId=${batchJobInfo.batchJobId}" }
    }

    fun onCancelRequested(ev: DomainEvent) {
        val node = mapper.readTree(ev.body)
        val batchJobId = node["batchJobId"].asLong()
        log.info { "배치 스케줄 취소 요청 수신: batchJobId=$batchJobId" }
        schedulingUseCase.cancelJob(batchJobId)
        log.info { "배치 스케줄 취소 완료: batchJobId=$batchJobId" }
    }
}
