package com.idrsys.ailis.fobase.application.service

import com.idrsys.ailis.fobase.application.dto.request.holyYear.HolyYearSearchParam
import com.idrsys.ailis.fobase.application.dto.response.HolyYearResponse
import com.idrsys.ailis.fobase.application.required.repository.HolyYearCustomRepository
import com.idrsys.ailis.fobase.application.usecase.HolyYearUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class HolyYearService(
    private val holyYearCustomRepository: HolyYearCustomRepository
) : HolyYearUseCase {

    override fun findAll(param: HolyYearSearchParam): Flow<HolyYearResponse> {
        return holyYearCustomRepository.findAll(param).map { holyYear ->
            HolyYearResponse(
                holyId = holyYear.holyId,
                holyNm = holyYear.holyNm,
                holyDt = holyYear.holyDt,
                applyYear = holyYear.applyYear,
                useYn = holyYear.useYn
            )
        }
    }
}
