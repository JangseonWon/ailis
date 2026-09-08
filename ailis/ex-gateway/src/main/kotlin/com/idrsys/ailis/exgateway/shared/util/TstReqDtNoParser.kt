package com.idrsys.ailis.exgateway.shared.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter

object TstReqDtNoParser {
    private val DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd")

    /**
     * Parses "yyyyMMddN" format into (LocalDate, Long)
     * Example: "202401011234567" → Pair(LocalDate(2024,1,1), 1234567L)
     */
    fun parse(tstReqDtNo: String): Pair<LocalDate, Long> {
        require(tstReqDtNo.length > 8) { "Invalid tstReqDtNo format: $tstReqDtNo (expected yyyyMMddN)" }

        val tstReqDt = try {
            LocalDate.parse(tstReqDtNo.substring(0, 8), DATE_FORMATTER)
        } catch (e: Exception) {
            throw IllegalArgumentException("Invalid date in tstReqDtNo: ${tstReqDtNo.substring(0, 8)}")
        }

        val tstReqNo = tstReqDtNo.substring(8).toLongOrNull()
            ?: throw IllegalArgumentException("Invalid number in tstReqDtNo: ${tstReqDtNo.substring(8)}")

        return Pair(tstReqDt, tstReqNo)
    }
}
