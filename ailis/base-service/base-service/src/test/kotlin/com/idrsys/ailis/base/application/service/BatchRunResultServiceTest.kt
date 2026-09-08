package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.batchjob.BatchRunResultInsertCommand
import com.idrsys.ailis.base.application.dto.request.batchjob.BatchRunResultUpdateCommand
import com.idrsys.ailis.base.application.required.repository.BatchJobInfoRepository
import com.idrsys.ailis.base.application.required.repository.BatchRunResultRepository
import com.idrsys.ailis.base.domain.model.BatchRunResult
import com.idrsys.ailis.base.shared.exception.NotFoundException
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.Mockito.*
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.whenever
import java.time.LocalDateTime

class BatchRunResultServiceTest {

    private lateinit var batchRunResultRepository: BatchRunResultRepository
    private lateinit var batchJobInfoRepository: BatchJobInfoRepository
    private lateinit var batchRunResultService: BatchRunResultService

    @BeforeEach
    fun setUp() {
        batchRunResultRepository = mock(BatchRunResultRepository::class.java)
        batchJobInfoRepository = mock(BatchJobInfoRepository::class.java)
        batchRunResultService = BatchRunResultService(batchRunResultRepository, batchJobInfoRepository)
    }

    @Test
    fun `registerBatchRunResult should create new batch run result successfully`() = runTest {
        // Given
        val command = BatchRunResultInsertCommand(
            batchJobId = 1L,
            batchStatCd = "BS_RUN",
            startDtime = LocalDateTime.of(2024, 12, 3, 10, 0, 0),
            execParams = mapOf("param1" to "value1", "param2" to "value2"),
            creator = "data-coll-service"
        )

        val savedBatchRunResult = BatchRunResult(
            batchJobRunId = 100L,
            batchJobId = 1L,
            batchStatCd = "BS_RUN",
            startDtime = LocalDateTime.of(2024, 12, 3, 10, 0, 0),
            endDtime = null,
            procCnt = null,
            batchRunRslt = null,
            creator = "data-coll-service",
            createDtime = LocalDateTime.now(),
            updater = "data-coll-service",
            updateDtime = LocalDateTime.now()
        )

        whenever(batchRunResultRepository.save(any())).thenReturn(savedBatchRunResult)

        // When
        val result = batchRunResultService.registerBatchRunResult(command)

        // Then
        assertNotNull(result)
        assertEquals(100L, result.batchJobRunId)
        assertEquals(1L, result.batchJobId)
        assertEquals("BS_RUN", result.batchStatCd)
        assertEquals(command.startDtime, result.startDtime)
        assertNull(result.endDtime)
        assertNull(result.procCnt)
        assertNull(result.batchRunRslt)
        assertEquals("data-coll-service", result.creator)
        assertEquals("data-coll-service", result.updater)

        // Verify save was called with correct arguments
        val captor = argumentCaptor<BatchRunResult>()
        verify(batchRunResultRepository).save(captor.capture())

        val capturedEntity = captor.firstValue
        assertNull(capturedEntity.batchJobRunId) // New entity should have null ID
        assertEquals(1L, capturedEntity.batchJobId)
        assertEquals("BS_RUN", capturedEntity.batchStatCd)
        assertEquals(command.startDtime, capturedEntity.startDtime)
        assertEquals("data-coll-service", capturedEntity.creator)
    }

    @Test
    fun `updateBatchRunResult should update batch run result successfully`() = runTest {
        // Given
        val batchJobRunId = 100L
        val command = BatchRunResultUpdateCommand(
            batchStatCd = "BS_COMP",
            endDtime = LocalDateTime.of(2024, 12, 3, 10, 30, 0),
            procCnt = 150,
            batchRunRslt = "Success: 150 records processed",
            updater = "data-coll-service"
        )

        val existingBatchRunResult = BatchRunResult(
            batchJobRunId = 100L,
            batchJobId = 1L,
            batchStatCd = "BS_RUN",
            startDtime = LocalDateTime.of(2024, 12, 3, 10, 0, 0),
            endDtime = null,
            procCnt = null,
            batchRunRslt = null,
            creator = "data-coll-service",
            createDtime = LocalDateTime.now(),
            updater = "data-coll-service",
            updateDtime = LocalDateTime.now()
        )

        val updatedBatchRunResult = BatchRunResult(
            batchJobRunId = 100L,
            batchJobId = 1L,
            batchStatCd = "BS_COMP",
            startDtime = LocalDateTime.of(2024, 12, 3, 10, 0, 0),
            endDtime = LocalDateTime.of(2024, 12, 3, 10, 30, 0),
            procCnt = 150,
            batchRunRslt = "Success: 150 records processed",
            creator = "data-coll-service",
            createDtime = existingBatchRunResult.createDtime,
            updater = "data-coll-service",
            updateDtime = LocalDateTime.now()
        )

        whenever(batchRunResultRepository.findById(batchJobRunId)).thenReturn(existingBatchRunResult)
        whenever(batchRunResultRepository.save(any())).thenReturn(updatedBatchRunResult)

        // When
        val result = batchRunResultService.updateBatchRunResult(batchJobRunId, command)

        // Then
        assertNotNull(result)
        assertEquals(100L, result.batchJobRunId)
        assertEquals("BS_COMP", result.batchStatCd)
        assertEquals(command.endDtime, result.endDtime)
        assertEquals(150, result.procCnt)
        assertEquals("Success: 150 records processed", result.batchRunRslt)
        assertEquals("data-coll-service", result.updater)

        // Verify repository calls
        verify(batchRunResultRepository).findById(batchJobRunId)
        verify(batchRunResultRepository).save(any())
    }

    @Test
    fun `updateBatchRunResult should throw NotFoundException when batch run result not found`() = runTest {
        // Given
        val batchJobRunId = 999L
        val command = BatchRunResultUpdateCommand(
            batchStatCd = "BS_COMP",
            endDtime = LocalDateTime.of(2024, 12, 3, 10, 30, 0),
            procCnt = 150,
            batchRunRslt = "Success",
            updater = "data-coll-service"
        )

        whenever(batchRunResultRepository.findById(batchJobRunId)).thenReturn(null)

        // When & Then
        val exception = assertThrows<NotFoundException> {
            batchRunResultService.updateBatchRunResult(batchJobRunId, command)
        }

        assertEquals("BatchRunResult: $batchJobRunId not found", exception.message)

        // Verify findById was called but save was not
        verify(batchRunResultRepository).findById(batchJobRunId)
        verify(batchRunResultRepository, never()).save(any())
    }

    @Test
    fun `updateBatchRunResult should handle null optional fields`() = runTest {
        // Given
        val batchJobRunId = 100L
        val command = BatchRunResultUpdateCommand(
            batchStatCd = "BS_FAIL",
            endDtime = LocalDateTime.of(2024, 12, 3, 10, 30, 0),
            procCnt = null,
            batchRunRslt = null,
            updater = "data-coll-service"
        )

        val existingBatchRunResult = BatchRunResult(
            batchJobRunId = 100L,
            batchJobId = 1L,
            batchStatCd = "BS_RUN",
            startDtime = LocalDateTime.of(2024, 12, 3, 10, 0, 0),
            endDtime = null,
            procCnt = null,
            batchRunRslt = null,
            creator = "data-coll-service",
            createDtime = LocalDateTime.now(),
            updater = "data-coll-service",
            updateDtime = LocalDateTime.now()
        )

        val updatedBatchRunResult = BatchRunResult(
            batchJobRunId = 100L,
            batchJobId = 1L,
            batchStatCd = "BS_FAIL",
            startDtime = LocalDateTime.of(2024, 12, 3, 10, 0, 0),
            endDtime = LocalDateTime.of(2024, 12, 3, 10, 30, 0),
            procCnt = null,
            batchRunRslt = null,
            creator = "data-coll-service",
            createDtime = existingBatchRunResult.createDtime,
            updater = "data-coll-service",
            updateDtime = LocalDateTime.now()
        )

        whenever(batchRunResultRepository.findById(batchJobRunId)).thenReturn(existingBatchRunResult)
        whenever(batchRunResultRepository.save(any())).thenReturn(updatedBatchRunResult)

        // When
        val result = batchRunResultService.updateBatchRunResult(batchJobRunId, command)

        // Then
        assertNotNull(result)
        assertEquals("BS_FAIL", result.batchStatCd)
        assertNull(result.procCnt)
        assertNull(result.batchRunRslt)

        verify(batchRunResultRepository).findById(batchJobRunId)
        verify(batchRunResultRepository).save(any())
    }
}
