package com.idrsys.ailis.fotst.domain.service

import org.springframework.stereotype.Component
import java.time.LocalDate

@Component
class TatCalculator {

    fun calcTatDate(
        reqDt: LocalDate,
        tatday: Int,
        dayweek: String,
        holidays: Set<LocalDate>
    ): LocalDate {
        if (tatday == 0) return reqDt
        var count = 0
        var dt = reqDt
        while (count < tatday) {
            val iso = dt.dayOfWeek.value  // 1=Mon ... 7=Sun
            if (dayweek[iso - 1] == 'Y' && dt !in holidays) count++
            if (count < tatday) dt = dt.plusDays(1)
        }
        return dt
    }
}
