package com.idrsys.ailis.fotst.application.service

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.apache.poi.ss.usermodel.Cell
import org.apache.poi.ss.usermodel.CellType
import org.apache.poi.ss.usermodel.DataFormatter
import org.apache.poi.ss.usermodel.DateUtil
import org.apache.poi.ss.usermodel.FormulaEvaluator
import org.apache.poi.ss.usermodel.WorkbookFactory
import org.springframework.stereotype.Service
import java.io.ByteArrayInputStream
import java.time.format.DateTimeFormatter

@Service
class ExcelParseService {

    companion object {
        private val DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        private val DATETIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    }

    suspend fun parseExcel(
        fileBytes: ByteArray,
        fileExt: String,
        headerInclYn: Boolean,
        skipRowCnt: Int
    ): List<ExcelRowData> = withContext(Dispatchers.IO) {
        val effectiveSkip = (if (headerInclYn) 1 else 0) + skipRowCnt

        val workbook = WorkbookFactory.create(ByteArrayInputStream(fileBytes))
        val sheet = workbook.getSheetAt(0)

        val formatter = DataFormatter()
        val evaluator = workbook.creationHelper.createFormulaEvaluator()

        val result = mutableListOf<ExcelRowData>()

        for (rowIdx in effectiveSkip..sheet.lastRowNum) {
            val row = sheet.getRow(rowIdx) ?: continue
            val cells = mutableMapOf<Int, String>()

            val lastCellNum = row.lastCellNum.toInt()
            for (cellIdx in 0 until lastCellNum) {
                val cell = row.getCell(cellIdx) ?: continue
                val colIdx = cellIdx + 1
                cells[colIdx] = getCellValueAsString(cell, formatter, evaluator)
            }

            if (cells.values.any { it.isNotBlank() }) {
                result.add(ExcelRowData(rowNo = rowIdx + 1, cells = cells))
            }
        }

        workbook.close()
        result
    }

    private fun getCellValueAsString(
        cell: Cell,
        formatter: DataFormatter,
        evaluator: FormulaEvaluator
    ): String {
        val cellType = if (cell.cellType == CellType.FORMULA) {
            evaluator.evaluateFormulaCell(cell)
        } else {
            cell.cellType
        }

        if (cellType == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            val date = cell.localDateTimeCellValue
            return if (date.hour == 0 && date.minute == 0 && date.second == 0) {
                date.format(DATE_FORMAT)
            } else {
                date.format(DATETIME_FORMAT)
            }
        }

        return formatter.formatCellValue(cell, evaluator)
    }
}

data class ExcelRowData(
    val rowNo: Int,
    val cells: Map<Int, String>
)
