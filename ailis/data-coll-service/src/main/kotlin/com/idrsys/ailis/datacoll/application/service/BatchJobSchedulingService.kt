package com.idrsys.ailis.datacoll.application.service

import com.idrsys.ailis.datacoll.application.dto.batch.BatchJobInfoDto
import com.idrsys.common.batch.core.BatchJobContext
import com.idrsys.common.batch.core.BatchJobMetadata
import com.idrsys.common.batch.executor.BatchJobExecutor
import com.idrsys.ailis.datacoll.application.usecase.BatchJobSchedulingUseCase
import com.idrsys.common.batch.executor.BatchJobLockManager
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.*
import org.springframework.scheduling.TaskScheduler
import org.springframework.scheduling.support.CronTrigger
import org.springframework.stereotype.Service
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ScheduledFuture

/**
 * 배치 작업 동적 스케줄링 서비스 (코루틴 기반)
 *
 * 개선 사항:
 * - runBlocking 대신 CoroutineScope + launch 사용으로 스레드 블로킹 해소
 * - ThreadPoolTaskScheduler의 ExecutorService를 CoroutineDispatcher로 활용
 * - BatchJobLockManager를 통한 중복 실행 방지 (스케줄러/수동 실행 모두 보호)
 */
@Service
class BatchJobSchedulingService(
    private val scheduler: TaskScheduler,
    private val schedulerDispatcher: CoroutineDispatcher,
    private val batchJobExecutor: BatchJobExecutor,
    private val lockManager: BatchJobLockManager
) : BatchJobSchedulingUseCase {

    private val log = KotlinLogging.logger {}

    // 스케줄된 작업 추적
    private val scheduledJobs = ConcurrentHashMap<Long, ScheduledFuture<*>>()

    // 코루틴 스코프 (schedulerDispatcher 사용, SupervisorJob으로 작업 간 독립성 보장)
    private val coroutineScope = CoroutineScope(schedulerDispatcher + SupervisorJob())

    override suspend fun scheduleJob(batchJobInfo: BatchJobInfoDto) {
        val batchJobId = batchJobInfo.batchJobId
        val jobId = batchJobInfo.jobId
        val cronExpression = batchJobInfo.runSche

        try {
            // Cron Trigger 생성
            val trigger = CronTrigger(cronExpression)

            // 실행할 작업 정의 (코루틴 기반)
            val task = Runnable {
                // 비블로킹 방식으로 코루틴 시작
                coroutineScope.launch {
                    // LockManager를 통한 중복 실행 방지
                    // tryLock을 사용하여 이미 실행 중이면 스킵
                    if (!lockManager.tryLock(batchJobId)) {
                        log.warn {
                            "배치 작업 실행 스킵 (이전 실행 진행중): ${batchJobInfo.batchJobNm} (ID: $jobId)"
                        }
                        return@launch
                    }

                    try {
                        log.info { "배치 작업 시작: ${batchJobInfo.batchJobNm} (ID: $jobId)" }

                        batchJobExecutor.executeJob(
                            batchJobId,
                            jobId,
                            BatchJobContext(metadata = BatchJobMetadata(triggeredBy = batchJobInfo.picId))
                        )

                        log.info { "배치 작업 완료: ${batchJobInfo.batchJobNm} (ID: $jobId)" }
                    } catch (e: Exception) {
                        log.error(e) { "배치 작업 실행 실패: ${batchJobInfo.batchJobNm} (ID: $jobId)" }
                    } finally {
                        lockManager.unlock(batchJobId)
                    }
                }
            }

            // 스케줄 등록
            val scheduledFuture = scheduler.schedule(task, trigger)
                ?: throw IllegalStateException("스케줄 등록 실패")

            // 추적 Map에 저장
            scheduledJobs[batchJobId] = scheduledFuture

            log.info { "배치 작업 스케줄 등록 완료: ${batchJobInfo.batchJobNm} (cron: $cronExpression)" }
        } catch (e: Exception) {
            log.error(e) { "배치 작업 스케줄 등록 중 오류 발생: ${batchJobInfo.batchJobNm}" }
            throw e
        }
    }

    override fun cancelJob(batchJobId: Long) {
        scheduledJobs[batchJobId]?.let { scheduledFuture ->
            scheduledFuture.cancel(false)
            scheduledJobs.remove(batchJobId)
            lockManager.removeLock(batchJobId)
            log.info { "배치 작업 스케줄 취소: $batchJobId" }
        } ?: log.warn { "취소할 배치 작업을 찾을 수 없습니다: $batchJobId" }
    }

    override suspend fun rescheduleJob(batchJobInfo: BatchJobInfoDto) {
        cancelJob(batchJobInfo.batchJobId)
        scheduleJob(batchJobInfo)
    }

    override fun getScheduledJobIds(): Set<Long> {
        return scheduledJobs.keys.toSet()
    }

    override fun cancelAllJobs() {
        log.info { "모든 배치 작업 스케줄 취소 시작 (총 ${scheduledJobs.size}개)" }

        scheduledJobs.forEach { (jobId, future) ->
            try {
                future.cancel(false)
                log.debug { "배치 작업 스케줄 취소: $jobId" }
            } catch (e: Exception) {
                log.error(e) { "배치 작업 스케줄 취소 실패: $jobId" }
            }
        }

        scheduledJobs.clear()
        lockManager.clearAllLocks()

        // 코루틴 스코프 취소
        coroutineScope.cancel()

        log.info { "모든 배치 작업 스케줄 취소 완료" }
    }
}
