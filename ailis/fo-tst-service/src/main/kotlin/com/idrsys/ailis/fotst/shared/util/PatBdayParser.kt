package com.idrsys.ailis.fotst.shared.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

/**
 * 생년월일 문자열 파싱 (YYMMDD, YYYYMMDD, YYYY-MM-DD, YYYY.MM.DD, YYYY/MM/DD 지원)
 *
 * 6자리(YYMMDD) 입력 시 주민번호 뒷자리 첫 숫자로 세기를 판별한다.
 * - 1, 2 → 1900년대 / 3, 4 → 2000년대 / 9, 0 → 1800년대
 * - 주민번호 뒷자리가 없으면 YY ≤ 30 → 2000년대, YY > 30 → 1900년대 fallback
 */
object PatBdayParser {
    private val DATE_FORMATTERS = listOf(
        DateTimeFormatter.ISO_LOCAL_DATE,                          // YYYY-MM-DD
        DateTimeFormatter.ofPattern("yyyy.MM.dd"),                 // YYYY.MM.DD
        DateTimeFormatter.ofPattern("yyyy/MM/dd"),                 // YYYY/MM/DD
        DateTimeFormatter.BASIC_ISO_DATE                           // YYYYMMDD
    )

    /**
     * 예외를 던지지 않고 파싱을 시도한다.
     * @param raw 생년월일 문자열
     * @param patRrn2 주민번호 뒷자리 (첫 자리로 세기 판별, null이면 fallback)
     * @return 파싱 성공 시 LocalDate, 실패하거나 빈 값이면 null
     */
    fun tryParse(raw: String?, patRrn2: String? = null): LocalDate? {
        if (raw.isNullOrBlank()) return null
        val trimmed = raw.trim()

        // 6자리: YYMMDD → YYYYMMDD (주민번호 뒷자리 첫 숫자로 세기 판별)
        if (trimmed.length == 6 && trimmed.all { it.isDigit() }) {
            return try {
                val prefix = resolveCenturyPrefix(trimmed, patRrn2)
                LocalDate.parse("$prefix$trimmed", DateTimeFormatter.BASIC_ISO_DATE)
            } catch (e: DateTimeParseException) {
                null
            }
        }

        // 8자리 숫자: YYYYMMDD
        if (trimmed.length == 8 && trimmed.all { it.isDigit() }) {
            return try {
                LocalDate.parse(trimmed, DateTimeFormatter.BASIC_ISO_DATE)
            } catch (e: DateTimeParseException) {
                null
            }
        }

        // 여러 형식 시도 (YYYY-MM-DD, YYYY.MM.DD, YYYY/MM/DD)
        for (formatter in DATE_FORMATTERS) {
            try {
                return LocalDate.parse(trimmed, formatter)
            } catch (e: DateTimeParseException) {
                // 다음 형식 시도
            }
        }

        return null
    }

    /**
     * 주민번호 뒷자리 첫 숫자 기반 세기 prefix 결정
     * - 1, 2, 5, 6 → "19" (1900년대, 5/6은 외국인 1900년대)
     * - 3, 4, 7, 8 → "20" (2000년대, 7/8은 외국인 2000년대)
     * - 9, 0       → "18" (1800년대)
     * - 그 외/null  → YY 기준 fallback
     */
    private fun resolveCenturyPrefix(yymmdd: String, patRrn2: String?): String {
        val genderDigit = patRrn2?.firstOrNull()
        return when (genderDigit) {
            '1', '2', '5', '6' -> "19"
            '3', '4', '7', '8' -> "20"
            '9', '0' -> "18"
            else -> {
                val yy = yymmdd.substring(0, 2).toInt()
                if (yy <= 30) "20" else "19"
            }
        }
    }
}
