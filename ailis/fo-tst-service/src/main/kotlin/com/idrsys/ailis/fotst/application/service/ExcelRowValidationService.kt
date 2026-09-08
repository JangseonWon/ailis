package com.idrsys.ailis.fotst.application.service

import com.idrsys.ailis.fotst.application.dto.response.ErrEntry
import com.idrsys.ailis.fotst.application.required.external.SalesServicePort
import com.idrsys.ailis.fotst.application.required.repository.limsSendRule.LimsSendRuleCustomRepository
import com.idrsys.ailis.fotst.shared.util.PatBdayParser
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
    val errEntries: List<ErrEntry>?
)

/**
 * 최종 검증 결과
 */
data class ExcelRowValidationResult(
    val procStatCd: String,
    val errEntries: List<ErrEntry>?
)

/**
 * 엑셀 행별 후속 검증 (검사코드 매핑 + 생년월일 형식 + LIMS 필수값)
 * - processUpload(최초 업로드)와 revalidateRows(수정 후 검증)에서 공통으로 사용
 */
@Service
class ExcelRowValidationService(
    private val salesServicePort: SalesServicePort,
    private val limsSendRuleCustomRepository: LimsSendRuleCustomRepository,
    private val objectMapper: ObjectMapper
) {
    private val log = LoggerFactory.getLogger(javaClass)

    companion object {
        private val REF_ITEMS_PATTERN = Regex("^refItems\\((.+)\\)$")
    }

    suspend fun finalizeValidation(
        custCd: String,
        rows: List<ExcelRowValidationInput>,
        frgnAcctYn: Boolean = false
    ): Map<Int, ExcelRowValidationResult> {
        val allTstCodes = mutableSetOf<String>()
        val rowTstCodeMap = mutableMapOf<Int, List<String>>()
        val rowPatBdayMap = mutableMapOf<Int, String?>()
        val rowPatRrn2Map = mutableMapOf<Int, String?>()
        val rowPayloadMap = mutableMapOf<Int, Map<String, Any?>>()

        for (row in rows) {
            try {
                val payloadMap: Map<String, Any?> = objectMapper.readValue(row.payload)
                rowPayloadMap[row.rowNo] = payloadMap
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

        // 검사코드 검증 API 호출 (일괄) — 매핑 정보도 함께 수신
        val validateResult = if (allTstCodes.isNotEmpty()) {
            salesServicePort.validateCustTstMappings(custCd, allTstCodes.toList())
        } else {
            null
        }
        val invalidCodes = validateResult?.invalidCodes?.filterNotNull()?.toSet() ?: emptySet()

        // 거래처코드 → 내부코드 매핑 (LIMS 룰 조회용)
        val custToInternalMap = validateResult?.mappings
            ?.filter { it.tstCd != null }
            ?.associate { it.custTstCd to it.tstCd!! }
            ?: emptyMap()

        // LIMS 룰 조회 (해외 거래처만)
        val limsRules = if (frgnAcctYn && custToInternalMap.isNotEmpty()) {
            val internalTstCds = custToInternalMap.values.distinct()
            try {
                limsSendRuleCustomRepository.findRulesByTstCds(internalTstCds)
            } catch (e: Exception) {
                log.warn("LIMS 룰 조회 실패: ${e.message}")
                emptyList()
            }
        } else {
            emptyList()
        }

        return rows.associate { row ->
            var procStatCd = row.procStatCd
            val errEntries = (row.errEntries ?: emptyList()).toMutableList()

            // 검사코드 매핑 실패 확인
            val rowTstCodes = rowTstCodeMap[row.rowNo] ?: emptyList()
            if (rowTstCodes.isEmpty()) {
                errEntries.add(ErrEntry("TEST_CODE_REQUIRED", "Test code is required.", emptyList()))
                if (procStatCd == "VALID_OK") procStatCd = "VALID_FAIL"
            } else {
                val invalidRowCodes = rowTstCodes.filter { it in invalidCodes }
                if (invalidRowCodes.isNotEmpty()) {
                    val codes = invalidRowCodes.joinToString(", ")
                    errEntries.add(ErrEntry("TEST_CODE_MAPPING", "Test code mapping error: $codes", listOf(codes)))
                    procStatCd = "ERROR"
                }
            }

            // 생년월일 형식 확인 — 빈 값은 허용
            val patBday = rowPatBdayMap[row.rowNo]
            val patRrn2 = rowPatRrn2Map[row.rowNo]
            if (!patBday.isNullOrBlank() && PatBdayParser.tryParse(patBday, patRrn2) == null) {
                errEntries.add(ErrEntry("INVALID_PAT_BDAY", "Invalid date of birth format: $patBday", listOf(patBday)))
                if (procStatCd == "VALID_OK") procStatCd = "VALID_FAIL"
            }

            // LIMS 필수값 검증 (해외 거래처만)
            if (frgnAcctYn && limsRules.isNotEmpty()) {
                val payloadMap = rowPayloadMap[row.rowNo]
                if (payloadMap != null) {
                    val internalTstCds = rowTstCodes
                        .mapNotNull { custToInternalMap[it] }
                        .distinct()

                    for (rule in limsRules) {
                        if (rule.tstCd !in internalTstCds) continue
                        for (field in rule.requiredFields) {
                            if (!field.requiredYn) continue
                            if (field.sourceColumn.isNullOrBlank()) continue

                            val value = extractValueFromPayload(payloadMap, field.sourceColumn)
                            if (value.isNullOrBlank()) {
                                errEntries.add(
                                    ErrEntry(
                                        "LIMS_REQUIRED",
                                        "Required field missing: ${field.fieldCd}(${rule.tstCd})",
                                        listOf(field.fieldCd, rule.tstCd)
                                    )
                                )
                                if (procStatCd == "VALID_OK") procStatCd = "VALID_FAIL"
                            }
                        }
                    }
                }
            }

            row.rowNo to ExcelRowValidationResult(
                procStatCd,
                if (errEntries.isEmpty()) null else errEntries
            )
        }
    }

    /**
     * payload Map에서 sourceColumn에 해당하는 값을 추출
     * LimsSendRuleService.extractValue와 동일한 매핑 로직 (payload 기반)
     */
    @Suppress("UNCHECKED_CAST")
    private fun extractValueFromPayload(payload: Map<String, Any?>, sourceColumn: String): String? {
        val refMatch = REF_ITEMS_PATTERN.find(sourceColumn)
        if (refMatch != null) {
            val refCd = refMatch.groupValues[1]
            val refItems = payload["refItems"] as? List<Map<String, String?>> ?: return null
            return refItems.find { it["refCd"] == refCd }?.get("refCont")?.ifBlank { null }
        }

        return when (sourceColumn) {
            "patNm" -> (payload["patNm"] as? String)?.ifBlank { null }
            "patBday" -> (payload["patBday"] as? String)?.ifBlank { null }
            "patAge" -> payload["patAge"]?.toString()?.ifBlank { null }
            "patGenderCd" -> (payload["patGenderCd"] as? String)?.ifBlank { null }
            "hospChartNo" -> (payload["hospChartNo"] as? String)?.ifBlank { null }
            "mediSbjtNm" -> (payload["mediSbjtNm"] as? String)?.ifBlank { null }
            "sikRoom" -> (payload["sikRoom"] as? String)?.ifBlank { null }
            "drNm" -> (payload["drNm"] as? String)?.ifBlank { null }
            "spcmTakeDt" -> (payload["spcmTakeDt"] as? String)?.ifBlank { null }
            "remark" -> (payload["remark"] as? String)?.ifBlank { null }
            "custCd", "tstReqDt", "tstReqNo", "spcmCnt", "spcmNm" -> "skip"
            else -> null
        }
    }
}
