package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.ailis.req.shared.util.PatBdayParser
import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.readValue
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

/**
 * 검증 대상 행 (transform 직후의 결과)
 */
data class ExcelRowValidationInput(
    val rowNo: Int,
    val payload: String,
    val procStatCd: String,
    val errMsg: String?
)

/**
 * 최종 검증 결과
 */
data class ExcelRowValidationResult(
    val procStatCd: String,
    val errMsg: String?
)

/**
 * 엑셀 행별 후속 검증 (검사코드 매핑 + 생년월일 형식)
 * - processUpload(최초 업로드)와 revalidateRows(수정 후 검증)에서 공통으로 사용
 * - 등록(registerExcelRequest) 시점에만 걸리던 생년월일 파싱 검증을 여기서도 동일하게 적용해
 *   업로드/검증 단계에서 미리 잡히도록 한다.
 */
@Service
class ExcelRowValidationService(
    private val salesServicePort: SalesServicePort,
    private val objectMapper: ObjectMapper
) {
    private val log = LoggerFactory.getLogger(javaClass)

    suspend fun finalizeValidation(
        custCd: String,
        rows: List<ExcelRowValidationInput>
    ): Map<Int, ExcelRowValidationResult> {
        val allTstCodes = mutableSetOf<String>()
        val rowTstCodeMap = mutableMapOf<Int, List<String>>()
        val rowPatBdayMap = mutableMapOf<Int, String?>()
        val rowPatRrn2Map = mutableMapOf<Int, String?>()

        for (row in rows) {
            try {
                val payloadMap: Map<String, Any?> = objectMapper.readValue(row.payload)
                @Suppress("UNCHECKED_CAST")
                val tstItems = payloadMap["tstItems"] as? List<Map<String, String>> ?: emptyList()
                val tstCodes = tstItems.mapNotNull { it["tstCd"] }.filter { it.isNotBlank() }
                rowTstCodeMap[row.rowNo] = tstCodes
                if (tstCodes.isNotEmpty()) {
                    allTstCodes.addAll(tstCodes)
                }
                rowPatBdayMap[row.rowNo] = payloadMap["patBday"] as? String
                rowPatRrn2Map[row.rowNo] = payloadMap["patRrn2"] as? String
            } catch (e: Exception) {
                log.warn("Row ${row.rowNo} payload 파싱 실패: ${e.message}")
            }
        }

        // 검사코드 검증 API 호출 (일괄)
        val invalidCodes = if (allTstCodes.isNotEmpty()) {
            salesServicePort.validateCustTstMappings(custCd, allTstCodes.toList())
                ?.invalidCodes?.filterNotNull()?.toSet() ?: emptySet()
        } else {
            emptySet()
        }

        return rows.associate { row ->
            var procStatCd = row.procStatCd
            var errMsg = row.errMsg

            // 검사코드 매핑 실패 확인
            val rowTstCodes = rowTstCodeMap[row.rowNo] ?: emptyList()
            if (rowTstCodes.isEmpty()) {
                // 검사코드는 필수 (1행 = 1코드) - 비어있는 채로 통과되면 안 됨
                val tstCodeError = "검사코드는 필수입니다."
                if (procStatCd == "VALID_OK") procStatCd = "VALID_FAIL"
                errMsg = if (errMsg.isNullOrBlank()) tstCodeError else "$errMsg; $tstCodeError"
            } else {
                val invalidRowCodes = rowTstCodes.filter { it in invalidCodes }
                if (invalidRowCodes.isNotEmpty()) {
                    val tstCodeError = "검사코드 매핑 오류: ${invalidRowCodes.joinToString(", ")}"
                    procStatCd = "ERROR"
                    errMsg = if (errMsg.isNullOrBlank()) tstCodeError else "$errMsg; $tstCodeError"
                }
            }

            // 생년월일 형식 확인 (기존에는 registerExcelRequest 시점에만 걸리던 검증) - 빈 값은 허용
            val patBday = rowPatBdayMap[row.rowNo]
            val patRrn2 = rowPatRrn2Map[row.rowNo]
            if (!patBday.isNullOrBlank() && PatBdayParser.tryParse(patBday, patRrn2) == null) {
                val bdayError = "생년월일 형식이 올바르지 않습니다: $patBday"
                if (procStatCd == "VALID_OK") procStatCd = "VALID_FAIL"
                errMsg = if (errMsg.isNullOrBlank()) bdayError else "$errMsg; $bdayError"
            }

            row.rowNo to ExcelRowValidationResult(procStatCd, errMsg)
        }
    }
}
