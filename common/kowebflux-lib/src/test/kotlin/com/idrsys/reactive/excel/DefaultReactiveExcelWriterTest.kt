package com.idrsys.reactive.excel

import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class DefaultReactiveExcelWriterTest {

    private val writer = DefaultReactiveExcelWriter()

    @Test
    fun `should generate Excel from Flow`() = runTest {
        // Given
        val data = listOf(
            SimpleData(1, "First"),
            SimpleData(2, "Second"),
            SimpleData(3, "Third")
        )
        val dataFlow = data.asFlow()

        // When
        val resultFlow = writer.generateExcel(dataFlow, SimpleData::class, "test-report")
        val buffers = resultFlow.toList()

        // Then
        assertFalse(buffers.isEmpty())
        assertTrue(buffers.first().asByteBuffer().array().isNotEmpty())
    }

    @Test
    fun `should generate Excel from Collection`() = runTest {
        // Given
        val data = listOf(
            SimpleData(1, "First"),
            SimpleData(2, "Second")
        )

        // When
        val resultFlow = writer.generateExcel(data, SimpleData::class, "test-report")
        val buffers = resultFlow.toList()

        // Then
        assertFalse(buffers.isEmpty())
        assertTrue(buffers.first().asByteBuffer().array().isNotEmpty())
    }

    @Test
    fun `should handle empty collection`() = runTest {
        // Given
        val emptyData = emptyList<SimpleData>()

        // When
        val resultFlow = writer.generateExcel(emptyData, SimpleData::class, "empty-report")
        val buffers = resultFlow.toList()

        // Then
        assertFalse(buffers.isEmpty())
    }
}
