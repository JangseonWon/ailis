package com.idrsys.ailis.fotst.application.service

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.fotst.application.dto.response.ErrEntry
import com.idrsys.ailis.fotst.application.dto.response.TransformResult
import com.idrsys.ailis.fotst.application.dto.response.external.SalesIfFieldInfoResponse
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service

@Service
class ExcelTransformService(
    private val objectMapper: ObjectMapper
) {
    private val log = LoggerFactory.getLogger(ExcelTransformService::class.java)

    companion object {
        fun colIdxToLetter(colIdx: Int): String {
            var n = colIdx
            val sb = StringBuilder()
            while (n > 0) {
                n--
                sb.insert(0, ('A' + (n % 26)))
                n /= 26
            }
            return sb.toString()
        }
    }

    fun transform(
        rowData: ExcelRowData,
        fieldInfos: List<SalesIfFieldInfoResponse>
    ): TransformResult {
        val payload = mutableMapOf<String, Any?>()
        val tstItems = mutableListOf<Map<String, String>>()
        val refItems = mutableListOf<Map<String, String>>()
        val errors = mutableListOf<ErrEntry>()

        for (fieldInfo in fieldInfos) {
            val colIdx = fieldInfo.colIdx
            if (colIdx == null || colIdx < 1) continue

            val cellValue = rowData.cells[colIdx] ?: ""
            val hasValidationPattern = !fieldInfo.ifFieldExps.isNullOrBlank()
            if (cellValue.isBlank() && !hasValidationPattern) continue

            val fieldId = fieldInfo.ifFieldInfoId
            val fieldName = fieldInfo.ifFieldNm ?: fieldId
            val colLetter = colIdxToLetter(colIdx)

            when (fieldInfo.colType) {
                "CT_DIRECT" -> {
                    val path = fieldInfo.targetPath ?: continue
                    if (path.contains('|')) {
                        val paths = path.split('|')
                        val groups = extractRegexGroups(cellValue, fieldInfo.ifFieldExps)
                        if (groups.isEmpty()) {
                            errors.add(ErrEntry("INVALID_DATA", "$colLetter: $fieldName", listOf(fieldId, colLetter)))
                        } else {
                            paths.forEachIndexed { i, p ->
                                val groupVal = groups.getOrNull(i)
                                if (!groupVal.isNullOrBlank()) setNestedValue(payload, p, groupVal)
                            }
                        }
                    } else {
                        val (finalValue, validationError) = validateAndNormalize(cellValue, fieldInfo.ifFieldExps, fieldId, colLetter)
                        if (validationError != null) errors.add(validationError)
                        val existing = getNestedValue(payload, path)
                        val merged = if (existing != null) "$existing\n$finalValue" else finalValue
                        setNestedValue(payload, path, merged)
                    }
                }
                "CT_REF" -> {
                    val (finalValue, validationError) = validateAndNormalize(cellValue, fieldInfo.ifFieldExps, fieldId, colLetter)
                    if (validationError != null) errors.add(validationError)
                    fieldInfo.statDtlCd?.let { refCd ->
                        refItems.add(mapOf("refCd" to refCd, "refCont" to finalValue))
                    }
                }
                "CT_TST" -> {
                    val (finalValue, validationError) = validateAndNormalize(cellValue, fieldInfo.ifFieldExps, fieldId, colLetter)
                    if (validationError != null) errors.add(validationError)
                    tstItems.add(mapOf("tstCd" to finalValue, "spcmCd" to ""))
                }
            }
        }

        if (tstItems.isNotEmpty()) payload["tstItems"] = tstItems
        if (refItems.isNotEmpty()) payload["refItems"] = refItems

        val payloadJson = objectMapper.writeValueAsString(payload)
        val procStatCd = if (errors.isEmpty()) "VALID_OK" else "VALID_FAIL"
        val errEntries = if (errors.isEmpty()) null else errors

        return TransformResult(payloadJson, procStatCd, errEntries)
    }

    /**
     * 등록 시점에 payload의 원본값을 → 매핑으로 내부코드로 변환
     * - transform()에서는 검증만 하고 원본값을 유지하므로, 등록 전 이 메서드로 변환 수행
     */
    @Suppress("UNCHECKED_CAST")
    fun applyMappings(
        payload: MutableMap<String, Any?>,
        fieldInfos: List<SalesIfFieldInfoResponse>
    ) {
        for (fieldInfo in fieldInfos) {
            val exps = fieldInfo.ifFieldExps?.trim() ?: continue
            if (!exps.contains('→')) continue

            val mappings = exps.split(',').mapNotNull { entry ->
                val parts = entry.split('→')
                if (parts.size == 2) parts[0].trim().uppercase() to parts[1].trim() else null
            }.toMap()
            val targetValues = mappings.values.map { it.uppercase() }.toSet()

            when (fieldInfo.colType) {
                "CT_DIRECT" -> {
                    val path = fieldInfo.targetPath ?: continue
                    val value = (payload[path] as? String)?.trim() ?: continue
                    val upper = value.uppercase()
                    val mapped = mappings[upper]
                    if (mapped != null) {
                        payload[path] = mapped
                    } else if (upper in targetValues) {
                        // 이미 변환된 결과값이 입력된 경우 — 그대로 유지
                        payload[path] = mappings.values.first { it.uppercase() == upper }
                    }
                }
                "CT_REF" -> {
                    val refCd = fieldInfo.statDtlCd ?: continue
                    val refItems = payload["refItems"] as? MutableList<MutableMap<String, String?>> ?: continue
                    val item = refItems.find { it["refCd"] == refCd } ?: continue
                    val value = item["refCont"]?.trim() ?: continue
                    val upper = value.uppercase()
                    val mapped = mappings[upper]
                    if (mapped != null) {
                        item["refCont"] = mapped
                    } else if (upper in targetValues) {
                        item["refCont"] = mappings.values.first { it.uppercase() == upper }
                    }
                }
            }
        }
    }

    private fun validateAndNormalize(
        value: String,
        ifFieldExps: String?,
        fieldName: String,
        colLetter: String
    ): Pair<String, ErrEntry?> {
        if (ifFieldExps.isNullOrBlank()) return Pair(value, null)

        val cleanedExps = ifFieldExps.trim()

        // 키-값 매핑 형식: "A→B,C→D" — 키 또는 변환 결과값 허용, 원본값 유지 (변환은 등록 시점에 수행)
        if (cleanedExps.contains('→')) {
            val entries = cleanedExps.split(',').mapNotNull { entry ->
                val parts = entry.split('→')
                if (parts.size == 2) parts[0].trim().uppercase() to parts[1].trim().uppercase() else null
            }
            val allowedValues = entries.flatMap { (k, v) -> listOf(k, v) }.toSet()
            val trimmedValue = value.trim()
            return if (trimmedValue.uppercase() in allowedValues) {
                Pair(trimmedValue, null)
            } else {
                Pair(value, ErrEntry("INVALID_VALUE", "Col $colLetter: Invalid value ($trimmedValue) for $fieldName", listOf(fieldName, trimmedValue, colLetter)))
            }
        }

        // 정규식 패턴
        return try {
            val regex = Regex(cleanedExps)
            val trimmedValue = value.trim()
            val matchResult = regex.find(trimmedValue)

            if (matchResult != null) {
                val normalizedValue = if (matchResult.groupValues.size == 2 &&
                    matchResult.groupValues[1] != matchResult.value) {
                    matchResult.groupValues[1]
                } else {
                    matchResult.value
                }
                Pair(normalizedValue, null)
            } else {
                Pair(value, ErrEntry("INVALID_DATA", "Col $colLetter: Invalid data for $fieldName", listOf(fieldName, colLetter)))
            }
        } catch (e: Exception) {
            log.warn("정규식 처리 오류 (필드: $fieldName, 패턴: $cleanedExps): ${e.message}")
            Pair(value, ErrEntry("VALIDATION_FAILED", "Col $colLetter: Validation error for $fieldName", listOf(fieldName, colLetter)))
        }
    }

    private fun extractRegexGroups(value: String, pattern: String?): List<String> {
        if (pattern.isNullOrBlank()) return listOf(value)
        return try {
            val matchResult = Regex(pattern.trim()).find(value.trim()) ?: return emptyList()
            matchResult.groupValues.drop(1).filter { it.isNotEmpty() }
        } catch (e: Exception) {
            log.warn("정규식 캡처 오류 (패턴: $pattern): ${e.message}")
            emptyList()
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun getNestedValue(map: Map<String, Any?>, path: String): Any? {
        val parts = path.split(".")
        var current: Map<String, Any?> = map
        for (i in 0 until parts.size - 1) {
            current = (current[parts[i]] as? Map<String, Any?>) ?: return null
        }
        return current[parts.last()]
    }

    @Suppress("UNCHECKED_CAST")
    private fun setNestedValue(map: MutableMap<String, Any?>, path: String, value: Any?) {
        val parts = path.split(".")
        var current: MutableMap<String, Any?> = map

        for (i in 0 until parts.size - 1) {
            val part = parts[i]
            current = current.getOrPut(part) { mutableMapOf<String, Any?>() } as MutableMap<String, Any?>
        }

        current[parts.last()] = value
    }
}
