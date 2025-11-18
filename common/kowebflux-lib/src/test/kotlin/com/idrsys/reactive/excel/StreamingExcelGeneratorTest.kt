package com.idrsys.reactive.excel

import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import java.io.ByteArrayInputStream

class StreamingExcelGeneratorTest {

    private val generator = StreamingExcelGenerator()

    @Test
    fun `should generate Excel from Flow with correct headers and data`() = runTest {
        // Given
        val data = listOf(
            SampleExcelData(1L, "홍길동", 30, 50000.0, true, "테스트 데이터 1"),
            SampleExcelData(2L, "김철수", 25, 45000.0, false, "테스트 데이터 2"),
            SampleExcelData(3L, "이영희", 35, 60000.0, true, null)
        )
        val dataFlow = data.asFlow()

        // When
        val resultFlow = generator.generate(dataFlow, SampleExcelData::class)
        val buffers = resultFlow.toList()

        // Then
        assertFalse(buffers.isEmpty(), "Result should not be empty")

        // Verify Excel content
        val excelBytes = buffers.first().asByteBuffer().array()
        val workbook = XSSFWorkbook(ByteArrayInputStream(excelBytes))
        val sheet = workbook.getSheetAt(0)

        // Verify header row
        val headerRow = sheet.getRow(0)
        assertEquals("ID", headerRow.getCell(0).stringCellValue)
        assertEquals("이름", headerRow.getCell(1).stringCellValue)
        assertEquals("나이", headerRow.getCell(2).stringCellValue)
        assertEquals("급여", headerRow.getCell(3).stringCellValue)
        assertEquals("활성화", headerRow.getCell(4).stringCellValue)
        assertEquals("설명", headerRow.getCell(5).stringCellValue)

        // Verify data rows
        val firstDataRow = sheet.getRow(1)
        assertEquals(1.0, firstDataRow.getCell(0).numericCellValue, 0.001)
        assertEquals("홍길동", firstDataRow.getCell(1).stringCellValue)
        assertEquals(30.0, firstDataRow.getCell(2).numericCellValue, 0.001)
        assertEquals(50000.0, firstDataRow.getCell(3).numericCellValue, 0.001)
        assertTrue(firstDataRow.getCell(4).booleanCellValue)
        assertEquals("테스트 데이터 1", firstDataRow.getCell(5).stringCellValue)

        // Verify row count (header + 3 data rows)
        assertEquals(4, sheet.physicalNumberOfRows)

        workbook.close()
    }

    @Test
    fun `should generate Excel from empty Flow`() = runTest {
        // Given
        val emptyFlow = emptyList<SimpleData>().asFlow()

        // When
        val resultFlow = generator.generate(emptyFlow, SimpleData::class)
        val buffers = resultFlow.toList()

        // Then
        assertFalse(buffers.isEmpty())

        // Verify Excel has only header row
        val excelBytes = buffers.first().asByteBuffer().array()
        val workbook = XSSFWorkbook(ByteArrayInputStream(excelBytes))
        val sheet = workbook.getSheetAt(0)

        // Should have header row
        assertEquals(1, sheet.physicalNumberOfRows)
        val headerRow = sheet.getRow(0)
        assertEquals("번호", headerRow.getCell(0).stringCellValue)
        assertEquals("내용", headerRow.getCell(1).stringCellValue)

        workbook.close()
    }

    @Test
    fun `should handle large data set efficiently`() = runTest {
        // Given: Large data set (1000 rows)
        val largeData = (1..1000).map { i ->
            SimpleData(i, "Content $i")
        }
        val dataFlow = largeData.asFlow()

        // When
        val resultFlow = generator.generate(dataFlow, SimpleData::class)
        val buffers = resultFlow.toList()

        // Then
        assertFalse(buffers.isEmpty())

        // Verify row count
        val excelBytes = buffers.first().asByteBuffer().array()
        val workbook = XSSFWorkbook(ByteArrayInputStream(excelBytes))
        val sheet = workbook.getSheetAt(0)

        assertEquals(1001, sheet.physicalNumberOfRows) // header + 1000 data rows

        workbook.close()
    }

    @Test
    fun `should handle null values correctly`() = runTest {
        // Given
        val data = listOf(
            SampleExcelData(1L, "Test", 30, 50000.0, true, null)
        )
        val dataFlow = data.asFlow()

        // When
        val resultFlow = generator.generate(dataFlow, SampleExcelData::class)
        val buffers = resultFlow.toList()

        // Then
        val excelBytes = buffers.first().asByteBuffer().array()
        val workbook = XSSFWorkbook(ByteArrayInputStream(excelBytes))
        val sheet = workbook.getSheetAt(0)

        val dataRow = sheet.getRow(1)
        val nullCell = dataRow.getCell(5)
        assertEquals("", nullCell.stringCellValue)

        workbook.close()
    }
}
