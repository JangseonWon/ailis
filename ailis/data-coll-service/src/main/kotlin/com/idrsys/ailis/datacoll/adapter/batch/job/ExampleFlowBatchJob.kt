package com.idrsys.ailis.datacoll.adapter.batch.job

import com.idrsys.common.batch.core.BatchJob
import com.idrsys.common.batch.core.BatchJobComponent
import com.idrsys.common.batch.core.BatchJobContext
import com.idrsys.common.batch.core.getLocalDateTime
import com.idrsys.common.batch.flow.flowBatchJob
import com.idrsys.common.batch.model.JobExecStatistics
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.time.LocalDateTime

/**
 * Kotlin Flow를 사용한 배치 작업 예제
 *
 * Hierarchical DSL을 사용하여 대용량 데이터를 메모리 효율적으로 청크 단위 처리합니다.
 *
 * **처리 흐름**:
 * 1. config: 배치 설정 (청크 크기, 오류 처리)
 * 2. pipeline.reader: Flow 데이터 소스 생성 (1000건, 1% 오류율)
 * 3. pipeline.processor: 각 항목을 변환
 * 4. pipeline.writer: 청크 단위로 저장 (100건씩)
 * 5. 오류 발생 시 해당 항목만 건너뛰고 계속 진행
 *
 * **Hierarchical DSL 사용으로 인한 개선**:
 * - Config와 Pipeline의 명확한 분리
 * - Context 전체 접근 (metadata, params)
 * - 표준 로깅 자동화
 * - 통계 변환 자동화
 * - 선언적 구문으로 가독성 향상
 */
@BatchJobComponent(jobId = "EXAMPLE_FLOW_BATCH_JOB")
class ExampleFlowBatchJob : BatchJob {

    private val log = KotlinLogging.logger {}

    // ========================================
    // Parameter 생성
    // ========================================

    data class ReqParam(
        val startHH: LocalDateTime,
        val endHH: LocalDateTime
    )

    override fun makeParam(context: BatchJobContext): Map<String, Any> =
        if (context.params.isEmpty()) {
            // 스케줄에 의한 실행, 또는 실행 parameter가 없음. 현재 시간 기준으로 이전 1시간이 대상
            val now = LocalDateTime.now()
            val endHH = now.withMinute(0).withSecond(0).withNano(0)
            val startHH = endHH.minusHours(1)

            mapOf("startHH" to startHH, "endHH" to endHH)
        } else {
            // 재 실행 또는 수동 실행
            // JSON에서 String으로 전달된 datetime을 LocalDateTime으로 변환
            val startHH = context.params.getLocalDateTime("startHH")
            val endHH = context.params.getLocalDateTime("endHH")

            mapOf("startHH" to startHH, "endHH" to endHH)
        }

    // ========================================
    // Hierarchical DSL 기반 Executor 구성
    // ========================================

    private val executor = flowBatchJob<SourceData, TargetData> {
        config {
            chunkSize = 100
            skipOnError = true
        }

        pipeline {
            reader { context ->
                // Context 전체 접근 가능
                val startHH = requireNotNull(context.params["startHH"] as? LocalDateTime) {
                    "Required parameter 'startHH' is missing or invalid"
                }
                val endHH = requireNotNull(context.params["endHH"] as? LocalDateTime) {
                    "Required parameter 'endHH' is missing or invalid"
                }
                val reqParam = ReqParam(startHH, endHH)

                // 실제 구현: return sourceRepository.findByDateRange(startHH, endHH)
                createMockDataSource(reqParam)
            }

            processor { item, _ ->
                // Item + Context 모두 사용 가능
                // 오류 시뮬레이션
                if (item.status == "ERROR") {
                    throw IllegalStateException("처리 불가능한 데이터: ${item.id}")
                }

                TargetData(
                    id = item.id,
                    processedValue = item.value.uppercase(),
                    processedAt = LocalDateTime.now()
                )
            }

            writer { chunk, _ ->
                // Chunk + Context 모두 사용 가능
                log.debug { "청크 저장: ${chunk.size}건" }
                // 실제 구현: targetRepository.saveAll(chunk).collect()
            }
        }
    }

    // ========================================
    // BatchJob 구현
    // ========================================

    override suspend fun execute(context: BatchJobContext): JobExecStatistics {
        return executor.execute(context)
    }

    // ========================================
    // Helper Methods
    // ========================================

    /**
     * 모의 데이터 소스 (실제로는 R2DBC repository.findAll()을 사용)
     *
     * 1000건의 데이터를 생성하며, 100번째마다 오류 상태로 설정하여 1% 오류율 시뮬레이션
     */
    private fun createMockDataSource(reqParam: ReqParam): Flow<SourceData> = flow {
        for (i in 1..1000L) {
            emit(SourceData(
                id = i,
                value = "data-$i",
                status = if (i % 100 == 0L) "ERROR" else "PENDING"  // 1% 오류율
            ))
        }
    }

}

/**
 * 예제 소스 데이터
 *
 * Flow 배치 처리의 입력 데이터 타입 예시
 *
 * @property id 데이터 고유 식별자
 * @property value 처리할 데이터 값
 * @property status 데이터 상태 (PENDING, ERROR 등)
 */
data class SourceData(
    val id: Long,
    val value: String,
    val status: String
)

/**
 * 예제 타겟 데이터
 *
 * Flow 배치 처리의 출력 데이터 타입 예시
 *
 * @property id 원본 데이터 식별자
 * @property processedValue 처리된 데이터 값
 * @property processedAt 처리 완료 시각
 */
data class TargetData(
    val id: Long,
    val processedValue: String,
    val processedAt: LocalDateTime
)
