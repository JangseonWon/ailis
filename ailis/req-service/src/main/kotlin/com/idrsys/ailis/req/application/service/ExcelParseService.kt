package com.idrsys.ailis.req.application.service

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

/**
 * 엑셀 파싱 서비스
 * Apache POI를 사용하여 엑셀 파일을 파싱합니다.
 */
@Service
class ExcelParseService {

    companion object {
        // 날짜 형식 통일: YYYY-MM-DD
        private val DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        // 날짜+시간 형식: YYYY-MM-DD HH:mm:ss
        private val DATETIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    }

    /**
     * 엑셀 파일을 파싱하여 행 데이터 목록을 반환합니다.
     *
     * @param fileBytes 엑셀 파일 바이트 배열
     * @param fileExt 파일 확장자 (xlsx, xls)
     * @param headerInclYn 헤더 포함 여부 (true면 첫 행 스킵)
     * @param skipRowCnt 추가로 건너뛸 행 수
     * @return 파싱된 행 데이터 목록
     */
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
                val colIdx = cellIdx + 1  // 1-based index
                cells[colIdx] = getCellValueAsString(cell, formatter, evaluator)
            }

            // 빈 행이 아닌 경우에만 추가
            if (cells.values.any { it.isNotBlank() }) {
                result.add(ExcelRowData(rowNo = rowIdx + 1, cells = cells))
            }
        }

        workbook.close()
        result
    }

    /**
     * 셀 값을 문자열로 변환합니다.
     * 날짜 셀은 YYYY-MM-DD 또는 YYYY-MM-DD HH:mm:ss 형식으로 통일합니다.
     */
    private fun getCellValueAsString(
        cell: Cell,
        formatter: DataFormatter,
        evaluator: FormulaEvaluator
    ): String {
        // 수식 셀인 경우 평가 후 처리
        val cellType = if (cell.cellType == CellType.FORMULA) {
            evaluator.evaluateFormulaCell(cell)
        } else {
            cell.cellType
        }

        // 숫자 셀이면서 날짜 형식인 경우 특별 처리
        if (cellType == CellType.NUMERIC && DateUtil.isCellDateFormatted(cell)) {
            val date = cell.localDateTimeCellValue
            // 시간 정보가 있는지 확인 (00:00:00이 아닌 경우)
            return if (date.hour == 0 && date.minute == 0 && date.second == 0) {
                date.format(DATE_FORMAT)  // YYYY-MM-DD
            } else {
                date.format(DATETIME_FORMAT)  // YYYY-MM-DD HH:mm:ss
            }
        }

        // 그 외의 경우 기본 DataFormatter 사용
        return formatter.formatCellValue(cell, evaluator)
    }
}

/**
 * 엑셀 행 데이터
 * @param rowNo 행 번호 (1-based)
 * @param cells 컬럼 인덱스(1-based) → 셀 값 맵
 */
data class ExcelRowData(
    val rowNo: Int,
    val cells: Map<Int, String>
)
