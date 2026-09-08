package com.idrsys.ailis.cdcsync.application.transform

import org.springframework.stereotype.Component
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset

@Component
class MssqlTypeTransformer {

    // Debezium이 date → epoch days(Int) 또는 epoch millis(Long)로 변환해서 보냄
    // Int면 epoch days, Long이면 epoch millis로 처리 (실제 포맷 확인 후 필요 시 수정)
    fun toLocalDate(value: Any?): LocalDate? {
        if (value == null) return null
        return when (value) {
            is Int    -> LocalDate.ofEpochDay(value.toLong())
            is Long   -> LocalDate.ofInstant(Instant.ofEpochMilli(value), ZoneOffset.UTC)
            is Number -> LocalDate.ofEpochDay(value.toLong())
            else      -> null
        }
    }

    // Debezium이 datetime2 → epoch milliseconds(Long)로 변환해서 보냄
    fun epochMillisToLocalDateTime(value: Any?): LocalDateTime? {
        if (value == null) return null
        val millis = when (value) {
            is Long -> value
            is Int -> value.toLong()
            is Number -> value.toLong()
            else -> return null
        }
        return LocalDateTime.ofInstant(Instant.ofEpochMilli(millis), ZoneOffset.UTC)
    }

    // Debezium이 bit → Boolean으로 변환해서 보냄 (그대로 사용)
    fun toBoolean(value: Any?): Boolean? {
        if (value == null) return null
        return when (value) {
            is Boolean -> value
            is Int -> value != 0
            is String -> value == "1" || value.lowercase() == "true"
            else -> null
        }
    }

    // Debezium이 money → Double로 변환해서 보냄 (decimal.handling.mode=double 설정)
    fun toDouble(value: Any?): Double? {
        if (value == null) return null
        return when (value) {
            is Double -> value
            is Number -> value.toDouble()
            is String -> value.toDoubleOrNull()
            else -> null
        }
    }
}
