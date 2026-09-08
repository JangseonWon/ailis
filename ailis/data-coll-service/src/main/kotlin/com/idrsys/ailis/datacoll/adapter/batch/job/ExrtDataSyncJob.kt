package com.idrsys.ailis.datacoll.adapter.batch.job

import com.idrsys.ailis.datacoll.application.usecase.ExrtDataSyncUseCase
import com.idrsys.ailis.datacoll.domain.model.exrt.ExrtInfo
import com.idrsys.ailis.datacoll.domain.model.exrt.ExrtSaveCommand
import com.idrsys.common.batch.core.BatchJob
import com.idrsys.common.batch.core.BatchJobComponent
import com.idrsys.common.batch.core.BatchJobContext
import com.idrsys.common.batch.flow.flowBatchJob
import com.idrsys.common.batch.model.JobExecStatistics
import io.github.oshai.kotlinlogging.KotlinLogging
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * 환율 데이터 동기화 배치
 *
 * Job ID: EXRT_DATA_SYNC_JOB
 *
 * 데이터 흐름:
 * 1. 한국수출입은행 API 호출 → ExrtInfo Flow
 * 2. 필터링 및 변환 → ExrtSaveCommand
 * 3. sales-service 배치 등록 API 호출
 */
@BatchJobComponent(jobId = "EXRT_DATA_SYNC_JOB")
class ExrtDataSyncJob(
    private val useCase: ExrtDataSyncUseCase
) : BatchJob {

    private val log = KotlinLogging.logger {}

    // ========================================
    // Parameter 생성
    // ========================================

    override fun makeParam(context: BatchJobContext): Map<String, Any> =
        if (context.params.isEmpty()) {
            // 스케줄 실행: 현재 날짜를 대상
            mapOf("searchDate" to LocalDate.now().minusDays(1).format(DateTimeFormatter.ofPattern("yyyyMMdd")))
        } else {
            // 재실행 또는 수동 실행: context.params에서 searchDate 추출
            requireNotNull(context.params["searchDate"]) {
                "Required parameter 'searchDate' is missing or invalid"
            }
            context.params
        }

    // ========================================
    // flowBatchJob Executor 구성
    // ========================================

    private val executor = flowBatchJob<ExrtInfo, ExrtSaveCommand> {
        config {
            chunkSize = 10              // 청크 크기 (한 트랜잭션당 10건)
            skipOnError = false         // 오류 발생 시 중단
            retryPredicate = { _, attempt -> attempt <= 3 }  // 최대 3회 시도 (2회 재시도)
        }

        pipeline {
            // ========================================
            // Reader: 환율 API 호출
            // ========================================
            reader { context ->
                val searchDate = requireNotNull(context.params["searchDate"] as? String) {
                    "Required parameter 'searchDate' is missing or invalid"
                }
                useCase.readExrtData(searchDate)
            }

            // ========================================
            // Processor: 필터링 및 변환
            // ========================================
            processor { item, context ->
                val searchDate = requireNotNull(context.params["searchDate"] as? String) {
                    "Required parameter 'searchDate' is missing or invalid"
                }
                useCase.processExrtData(item, searchDate)
                // null 반환 시 자동 skip
            }

            // ========================================
            // Writer: sales-service API 호출
            // ========================================
            writer { chunk, _ ->
                useCase.writeExrtData(chunk)
                log.info { "환율 데이터 chunk 완료: ${chunk.size}건" }
            }
        }
    }

    // ========================================
    // BatchJob 구현
    // ========================================

    override suspend fun execute(context: BatchJobContext): JobExecStatistics {
        log.info { "환율 데이터 동기화 배치 시작: searchDate=${context.params["searchDate"]}" }
        return executor.execute(context)
    }
}
