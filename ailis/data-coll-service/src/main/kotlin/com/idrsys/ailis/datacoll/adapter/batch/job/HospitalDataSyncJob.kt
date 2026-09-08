package com.idrsys.ailis.datacoll.adapter.batch.job

import com.idrsys.ailis.datacoll.application.usecase.HospitalDataSyncUseCase
import com.idrsys.ailis.datacoll.domain.model.hospital.*
import com.idrsys.common.batch.core.BatchJob
import com.idrsys.common.batch.core.BatchJobComponent
import com.idrsys.common.batch.core.BatchJobContext
import com.idrsys.common.batch.flow.flowBatchJob
import com.idrsys.common.batch.model.JobExecStatistics
import io.github.oshai.kotlinlogging.KotlinLogging
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Hospital Data Synchronization Job
 *
 * Migrated from sales-service HospitalDataService.executeHospitalDataSynchronization()
 *
 * This job is responsible for:
 * - Configuring batch processing framework (chunk size, error handling)
 * - Defining reader-processor-writer pipeline structure
 * - Delegating actual business logic to HospitalDataSyncUseCase
 *
 * Processing flow:
 * 1. Reader: Fetch all customers with careInstId (via UseCase)
 * 2. Processor: For each customer, call external API and prepare data (via UseCase)
 * 3. Writer: Save to database in chunk transaction (via UseCase)
 */
@BatchJobComponent(jobId = "HOSPITAL_DATA_SYNC_JOB")
class HospitalDataSyncJob(
    private val useCase: HospitalDataSyncUseCase
) : BatchJob {

    private val log = KotlinLogging.logger {}

    // ========================================
    // Parameter 생성
    // ========================================

    override fun makeParam(context: BatchJobContext): Map<String, Any> =
        if (context.params.isEmpty()) {
            // 현재월 기준으로 처리
            mapOf("yyyyMM" to LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMM")))
        } else {
            // 재 실행 또는 수동 실행
            // JSON에서 String으로 전달된 datetime을 LocalDateTime으로 변환
            requireNotNull(context.params["yyyyMM"]) {
                "Required parameter 'yyyyMM' is missing or invalid"
            }
            context.params
        }

    // ========================================
    // flowBatchJob Executors
    // ========================================

    /**
     * Hospital closure data synchronization executor
     *
     * Batch Framework Configuration:
     * - Chunk size: 10 items per transaction
     * - Error handling: Skip failed items and continue processing
     */
    private val closureDataExecutor = flowBatchJob<HospitalClosureInfo, HospitalDataSyncUseCase.ClosureUpdateData> {
        config {
            chunkSize = 10
            skipOnError = false
            retryPredicate = { _, attempt -> attempt <= 3 }     // 실패 시 2회 재 시도
        }

        pipeline {
            reader { context ->
                log.info { "Starting hospital closure data synchronization" }
                useCase.readHospitalClosureData(context.params["yyyyMM"].toString())
            }

            processor { closureInfo, _ ->
                useCase.processClosureData(closureInfo)
            }

            writer { chunk, _ ->
                useCase.writeClosureData(chunk)
                log.info { "Closure data chunk completed: ${chunk.size} items" }
            }
        }
    }

    /**
     * Main hospital data synchronization executor
     *
     * Batch Framework Configuration:
     * - Chunk size: 10 items per transaction
     * - Error handling: Skip failed items and continue processing
     */
    private val mainExecutor = flowBatchJob<CustWithHospitalMst, HospitalDataSyncUseCase.TargetData> {
        config {
            chunkSize = 10  // Chunk-based transaction processing
            skipOnError = false  // Continue processing even if one fails
            retryPredicate = { _, attempt -> attempt <= 3 }     // 실패 시 2회 재 시도
        }

        pipeline {
            reader { context ->
                log.info { "Starting hospital data synchronization" }
                useCase.readCustomersWithHospitalMst()
            }

            processor { custWithHospitalMst, _ ->
                useCase.processHospitalData(custWithHospitalMst)
            }

            writer { chunk, _ ->
                useCase.writeHospitalData(chunk)
                log.info { "Chunk completed: ${chunk.size} items" }
            }
        }
    }

    // ========================================
    // BatchJob Interface
    // ========================================

    override suspend fun execute(context: BatchJobContext): JobExecStatistics {
        // 1. Hospital closure data synchronization (선행 작업)
        try {
            closureDataExecutor.execute(context)
        } catch (e: Exception) {
            log.error(e) { "Failed to sync hospital closure data" }
        }

        // 2. Main hospital data synchronization (후행 작업)
        return mainExecutor.execute(context)
    }
}
