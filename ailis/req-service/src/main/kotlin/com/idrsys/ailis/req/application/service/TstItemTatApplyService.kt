package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.required.external.BaseServicePort
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.domain.model.TstItem
import com.idrsys.ailis.req.domain.service.TatCalculator
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class TstItemTatApplyService(
    private val tstItemCustomRepository: TstItemCustomRepository,
    private val baseServicePort: BaseServicePort,
    private val tatCalculator: TatCalculator
) {

    suspend fun applyTatDt(tstItems: List<TstItem>, tstReqDt: LocalDate) {
        if (tstItems.isEmpty()) return

        val tatInfoMap = tstItemCustomRepository.findTatInfoMap(
            tstItems.map { it.tstCd }, tstReqDt
        )
        val holidays = baseServicePort.getHolyYears(listOf(tstReqDt.year))
            .map { it.holyDt }.toSet()

        tstItems.forEach { item ->
            tatInfoMap[item.tstCd]?.let { tat ->
                item.applyTatDt(
                    tatCalculator.calcTatDate(tstReqDt, tat.tstTatday, tat.tstDayweek, holidays)
                )
            }
        }
    }
}
