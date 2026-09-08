package com.idrsys.ailis.datacoll.adapter.batch.job

import com.idrsys.common.batch.core.BatchJobContext
import com.idrsys.common.batch.core.BatchJobMetadata
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * ExampleFlowBatchJob 통합 테스트
 *
 * Flow 배치 작업의 end-to-end 실행을 검증
 */
class ExampleFlowBatchJobTest {

    @Test
    fun `should execute flow batch job successfully`() = runTest {
        // Given
        val job = ExampleFlowBatchJob()
        val context = BatchJobContext()
        val reqParams = job.makeParam(context)
        val nwContext = context.copy(params = reqParams)

        // When
        val statistics = job.execute(nwContext)

        // Then
        assertNotNull(statistics, "statistics should not be null")
        assertTrue(statistics.isSucc, "batch should succeed")
        assertTrue(statistics.writeCount > 0, "Should process at least some records")
        assertTrue(statistics.writeCount < 1000, "Should skip some error records (1% error rate)")

        // 1% 오류율을 고려하면 약 990건 처리 예상
        assertTrue(statistics.writeCount in 985L..995L, "Expected ~990 records processed (1000 - 10 errors)")
        assertEquals(10L, statistics.skipCount, "Should skip 10 error records")
        assertEquals(10L, statistics.failedCount, "Should have 10 failed records")
        assertEquals(1000L, statistics.readCount, "Should read 1000 total records")
    }

    @Test
    fun `should handle manual trigger context`() = runTest {
        // Given
        val job = ExampleFlowBatchJob()
        val context = BatchJobContext(
            metadata = BatchJobMetadata(
                isManualTrigger = true,
                triggeredBy = "admin@test.com"
            )
        )
        val reqParams = job.makeParam(context)
        val nwContext = context.copy(params = reqParams)

        // When
        val statistics = job.execute(nwContext)

        // Then
        assertNotNull(statistics, "statistics should not be null")
        assertTrue(statistics.isSucc, "batch should succeed")
        assertTrue(statistics.writeCount > 0, "Should process at least some records")
    }

    @Test
    fun `should handle context with custom parameters`() = runTest {
        // Given
        val job = ExampleFlowBatchJob()
        val context = BatchJobContext(
            params = mapOf(
                "startHH" to LocalDateTime.of(2025, 12, 8, 15, 0),
                "endHH" to LocalDateTime.of(2025, 12, 8, 16, 0)
            ),
            metadata = BatchJobMetadata(
                isManualTrigger = false
            )
        )
        val reqParams = job.makeParam(context)
        val nwContext = context.copy(params = reqParams)

        // When
        val statistics = job.execute(nwContext)

        // Then
        assertNotNull(statistics, "statistics should not be null")
        assertTrue(statistics.isSucc, "batch should succeed")
        assertTrue(statistics.writeCount > 0, "Should process at least some records")
    }

    @Test
    fun `should return writeCount not readCount`() = runTest {
        // Given
        val job = ExampleFlowBatchJob()
        val context = BatchJobContext()
        val reqParams = job.makeParam(context)
        val nwContext = context.copy(params = reqParams)

        // When
        val statistics = job.execute(nwContext)

        // Then
        // writeCount는 성공한 건수만 (readCount는 전체 시도)
        // 1000건 중 10건 오류 발생 -> 990건 성공
        assertTrue(statistics.writeCount < statistics.readCount, "writeCount should not include skipped items")
        assertTrue(statistics.writeCount >= 990L, "Should include all successfully processed items")
        assertEquals(1000L, statistics.readCount, "Should read all items")
    }

    @Test
    fun `should execute without errors`() = runTest {
        // Given
        val job = ExampleFlowBatchJob()
        val context = BatchJobContext()
        val reqParams = job.makeParam(context)
        val nwContext = context.copy(params = reqParams)

        // When & Then - 예외 없이 실행되어야 함
        val statistics = job.execute(nwContext)

        // 정상 실행 완료
        assertNotNull(statistics, "statistics should not be null")
        assertTrue(statistics.isSucc, "batch should succeed")
    }

    @Test
    fun `should throw IllegalArgumentException when startHH is not LocalDateTime`() = runTest {
        // Given
        val job = ExampleFlowBatchJob()
        val context = BatchJobContext(
            params = mapOf(
                "startHH" to "not a LocalDateTime",  // String instead of LocalDateTime
                "endHH" to LocalDateTime.of(2025, 12, 8, 16, 0)
            )
        )

        // When & Then
        val exception = assertFailsWith<IllegalArgumentException> {
            job.makeParam(context)
        }
        assertTrue(exception.message?.contains("startHH") == true,
            "Exception message should mention 'startHH'")
    }

    @Test
    fun `should throw IllegalArgumentException when endHH is not LocalDateTime`() = runTest {
        // Given
        val job = ExampleFlowBatchJob()
        val context = BatchJobContext(
            params = mapOf(
                "startHH" to LocalDateTime.of(2025, 12, 8, 15, 0),
                "endHH" to 123  // Integer instead of LocalDateTime
            )
        )

        // When & Then
        val exception = assertFailsWith<IllegalArgumentException> {
            job.makeParam(context)
        }
        assertTrue(exception.message?.contains("endHH") == true,
            "Exception message should mention 'endHH'")
    }

    @Test
    fun `should throw IllegalArgumentException when startHH is missing`() = runTest {
        // Given
        val job = ExampleFlowBatchJob()
        val context = BatchJobContext(
            params = mapOf(
                "endHH" to LocalDateTime.of(2025, 12, 8, 16, 0)
                // startHH is missing
            )
        )

        // When & Then
        val exception = assertFailsWith<IllegalArgumentException> {
            job.makeParam(context)
        }
        assertTrue(exception.message?.contains("startHH") == true,
            "Exception message should mention 'startHH'")
    }

    @Test
    fun `should throw IllegalArgumentException when endHH is missing`() = runTest {
        // Given
        val job = ExampleFlowBatchJob()
        val context = BatchJobContext(
            params = mapOf(
                "startHH" to LocalDateTime.of(2025, 12, 8, 15, 0)
                // endHH is missing
            )
        )

        // When & Then
        val exception = assertFailsWith<IllegalArgumentException> {
            job.makeParam(context)
        }
        assertTrue(exception.message?.contains("endHH") == true,
            "Exception message should mention 'endHH'")
    }
}
