package com.idrsys.ailis.fotst.application.service

import com.idrsys.ailis.fotst.application.required.external.BaseServicePort
import com.idrsys.ailis.fotst.application.required.repository.tstItemCustom.TstItemCustomRepository
import com.idrsys.ailis.fotst.domain.model.RbsTstItem
import com.idrsys.ailis.fotst.domain.service.TatCalculator
import org.springframework.stereotype.Service
import java.time.LocalDate

@Service
class TstItemTatApplyService(
    private val tstItemCustomRepository: TstItemCustomRepository,
    private val baseServicePort: BaseServicePort,
    private val tatCalculator: TatCalculator
) {

    suspend fun applyTatDt(tstItems: List<RbsTstItem>, tstReqDt: LocalDate) {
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
