package com.idrsys.reactive.excel

import com.idrsys.web.excel.resource.DefaultDataFormatDecider
import com.idrsys.web.excel.resource.ExcelRenderLocation
import com.idrsys.web.excel.resource.ExcelRenderResource
import com.idrsys.web.excel.resource.ExcelRenderResourceFactory
import com.idrsys.web.excel.utils.SuperClassReflectionUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext
import org.apache.poi.ss.usermodel.Cell
import org.apache.poi.ss.usermodel.Row
import org.apache.poi.ss.usermodel.Sheet
import org.apache.poi.xssf.streaming.SXSSFSheet
import org.apache.poi.xssf.streaming.SXSSFWorkbook
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.core.io.buffer.DefaultDataBufferFactory
import java.io.ByteArrayOutputStream
import java.util.Date
import kotlin.reflect.KClass

/**
 * Streaming Excel Generator using Apache POI SXSSF
 *
 * This class generates Excel files in a streaming fashion using SXSSFWorkbook,
 * which keeps only a configurable portion of rows in memory at any time.
 * Blocking I/O operations are executed on Dispatchers.IO to prevent blocking event loop.
 */
class StreamingExcelGenerator {

    private val dataBufferFactory = DefaultDataBufferFactory()

    /**
     * Generate Excel file from Flow data source
     *
     * @param dataFlow Flow of data items
     * @param clazz KClass of data type with @ExcelColumn annotations
     * @return Flow of DataBuffer for streaming response
     */
    suspend fun <T : Any> generate(
        dataFlow: Flow<T>,
        clazz: KClass<T>
    ): Flow<DataBuffer> = flow {
        // Execute blocking POI operations on IO dispatcher
        val excelBytes = withContext(Dispatchers.IO) {
            generateExcelBytes(dataFlow, clazz.java)
        }

        // Convert to DataBuffer flow
        val buffer = dataBufferFactory.wrap(excelBytes)
        emit(buffer)
    }

    /**
     * Generate Excel bytes from data flow
     * This method contains blocking I/O and should be called on IO dispatcher
     */
    private suspend fun <T> generateExcelBytes(
        dataFlow: Flow<T>,
        javaClass: Class<T>
    ): ByteArray {
        // SXSSFWorkbook: Streaming version of XSSFWorkbook
        // Keeps only 100 rows in memory, flushes old rows to disk
        val workbook = SXSSFWorkbook(100)

        try {
            val sheet = workbook.createSheet("Sheet1") as SXSSFSheet

            // Track all columns for auto-sizing (required for SXSSFWorkbook)
            sheet.trackAllColumnsForAutoSizing()

            val resource = ExcelRenderResourceFactory.prepareRenderResource(
                javaClass,
                workbook,
                DefaultDataFormatDecider()
            )

            // Render header
            renderHeader(sheet, resource, 0, 0)

            // Render body rows from flow
            var rowIndex = 1
            dataFlow.collect { data ->
                renderBodyRow(sheet, resource, data as Any, rowIndex++, 0)
            }

            // Auto-size columns for better readability
            resource.dataFieldNames.forEachIndexed { index, _ ->
                sheet.autoSizeColumn(index)
            }

            // Write to byte array
            val outputStream = ByteArrayOutputStream()
            workbook.write(outputStream)
            return outputStream.toByteArray()
        } finally {
            workbook.close()
            workbook.dispose() // Delete temporary files
        }
    }

    /**
     * Render Excel header row
     */
    private fun renderHeader(
        sheet: Sheet,
        resource: ExcelRenderResource,
        rowIndex: Int,
        columnStartIndex: Int
    ) {
        val row = sheet.createRow(rowIndex)
        var columnIndex = columnStartIndex

        for (dataFieldName in resource.dataFieldNames) {
            val cell = row.createCell(columnIndex++)
            cell.setCellStyle(resource.getCellStyle(dataFieldName, ExcelRenderLocation.HEADER))
            cell.setCellValue(resource.getExcelHeaderName(dataFieldName))
        }
    }

    /**
     * Render Excel body row
     */
    private fun renderBodyRow(
        sheet: Sheet,
        resource: ExcelRenderResource,
        data: Any,
        rowIndex: Int,
        columnStartIndex: Int
    ) {
        val row = sheet.createRow(rowIndex)
        var columnIndex = columnStartIndex

        for (dataFieldName in resource.dataFieldNames) {
            val cell = row.createCell(columnIndex++)
            try {
                val field = SuperClassReflectionUtils.getField(data.javaClass, dataFieldName)
                field.isAccessible = true
                cell.setCellStyle(resource.getCellStyle(dataFieldName, ExcelRenderLocation.BODY))
                val cellValue = field.get(data)
                renderCellValue(cell, cellValue)
            } catch (e: Exception) {
                throw RuntimeException("Failed to render cell for field: $dataFieldName", e)
            }
        }
    }

    /**
     * Render cell value based on type
     */
    private fun renderCellValue(cell: Cell, cellValue: Any?) {
        when (cellValue) {
            null -> cell.setCellValue("")
            is Number -> cell.setCellValue(cellValue.toDouble())
            is Boolean -> cell.setCellValue(cellValue)
            is Date -> cell.setCellValue(cellValue)
            else -> cell.setCellValue(cellValue.toString())
        }
    }
}
