package com.idrsys.ailis.datacoll.adapter.batch.job

import com.idrsys.common.batch.core.BatchJob
import com.idrsys.common.batch.core.BatchJobComponent
import com.idrsys.common.batch.core.BatchJobContext
import com.idrsys.common.batch.model.JobExecStatistics
import io.github.oshai.kotlinlogging.KotlinLogging
import java.lang.management.ManagementFactory
import java.lang.management.MemoryUsage
import kotlin.math.roundToInt

/**
 * 시스템 상태 체크 배치 작업
 * JVM 메모리, 스레드, GC 정보 등을 주기적으로 로깅
 */
@BatchJobComponent(jobId = "SAMPLE_BATCH_JOB")
class SystemHealthCheckBatchJob : BatchJob {

    private val log = KotlinLogging.logger {}

    override suspend fun execute(context: BatchJobContext): JobExecStatistics {
        log.info { "========================================" }
        log.info { "시스템 상태 체크 시작" }
        if (context.metadata.isManualTrigger) {
            log.info { "수동 실행 by ${context.metadata.triggeredBy}" }
        }
        log.info { "========================================" }

        try {
            // 1. 메모리 정보 수집
            val memoryLog = logMemoryInfo()

            // 2. 스레드 정보 수집
            val threadLog = logThreadInfo()

            // 3. GC 정보 수집
            val garbageLog = logGarbageCollectionInfo()

            // 4. 런타임 정보 수집
            val runtimeLog = logRuntimeInfo()

            log.info { "========================================" }
            log.info { "시스템 상태 체크 완료" }
            log.info { "========================================" }

            // 시스템 체크 작업은 처리 건수가 없으므로 기본 성공 통계 반환
            return JobExecStatistics(isSucc = true, writeCount = 1, exitMessage = """$memoryLog
                $threadLog
                $garbageLog
                $runtimeLog
            """.trimIndent())
        } catch (e: Exception) {
            log.error(e) { "시스템 상태 체크 중 오류 발생" }
            throw e  // BatchJobExecutor가 실패 처리
        }
    }

    /**
     * 메모리 정보 로깅
     */
    private fun logMemoryInfo(): String {
        val memoryMXBean = ManagementFactory.getMemoryMXBean()
        val heapMemory: MemoryUsage = memoryMXBean.heapMemoryUsage
        val nonHeapMemory: MemoryUsage = memoryMXBean.nonHeapMemoryUsage

        val heapUsedMB = heapMemory.used / 1024 / 1024
        val heapMaxMB = heapMemory.max / 1024 / 1024
        val heapCommittedMB = heapMemory.committed / 1024 / 1024
        val heapUsagePercent = ((heapMemory.used.toDouble() / heapMemory.max) * 100).roundToInt()

        val nonHeapUsedMB = nonHeapMemory.used / 1024 / 1024
        val nonHeapCommittedMB = nonHeapMemory.committed / 1024 / 1024

        val logData = """[메모리 정보]
          - Heap 메모리: ${heapUsedMB}MB / ${heapMaxMB}MB (${heapUsagePercent}%)
          - Heap Committed: ${heapCommittedMB}MB
          - Non-Heap 메모리: ${nonHeapUsedMB}MB
          - Non-Heap Committed: ${nonHeapCommittedMB}MB
        """.trimIndent()

        log.info { logData }
        return logData
    }

    /**
     * 스레드 정보 로깅
     */
    private fun logThreadInfo(): String {
        val threadMXBean = ManagementFactory.getThreadMXBean()
        val threadCount = threadMXBean.threadCount
        val peakThreadCount = threadMXBean.peakThreadCount
        val daemonThreadCount = threadMXBean.daemonThreadCount
        val totalStartedThreadCount = threadMXBean.totalStartedThreadCount

        val logData = """[스레드 정보]
          - 활성 스레드: ${threadCount}개
          - 피크 스레드: ${peakThreadCount}개
          - 데몬 스레드: ${daemonThreadCount}개
          - 총 시작된 스레드: ${totalStartedThreadCount}개
        """.trimIndent()
        log.info { logData }
        return logData
    }

    /**
     * GC 정보 로깅
     */
    private fun logGarbageCollectionInfo(): String {
        val gcMXBeans = ManagementFactory.getGarbageCollectorMXBeans()

        val logData = StringBuilder()
        logData.append("[GC 정보]\n")
        gcMXBeans.forEach { gcBean ->
            val gcName = gcBean.name
            val gcCount = gcBean.collectionCount
            val gcTime = gcBean.collectionTime

            if (gcCount > 0) {
                logData.append("  - ${gcName}: ${gcCount}회 (총 ${gcTime}ms)\n" )
            } else {
                logData.append("  - ${gcName}: 실행 기록 없음\n" )
            }
        }

        log.info { logData.toString() }
        return logData.toString()
    }

    /**
     * 런타임 정보 로깅
     */
    private fun logRuntimeInfo(): String {
        val runtime = Runtime.getRuntime()
        val runtimeMXBean = ManagementFactory.getRuntimeMXBean()

        val availableProcessors = runtime.availableProcessors()
        val uptimeMillis = runtimeMXBean.uptime
        val uptimeMinutes = uptimeMillis / 1000 / 60
        val uptimeHours = uptimeMinutes / 60
        val remainingMinutes = uptimeMinutes % 60

        val logData = """[런타임 정보]
          - 가용 프로세서: ${availableProcessors}코어
          - JVM 업타임: ${uptimeHours}시간 ${remainingMinutes}분
          - JVM 이름: ${runtimeMXBean.vmName}
          - JVM 버전: ${runtimeMXBean.vmVersion}
        """.trimIndent()
        log.info { logData }
        return logData
    }
}
