package com.idrsys.ailis.fobase.application.usecase

import com.idrsys.ailis.fobase.application.dto.request.holyYear.HolyYearSearchParam
import com.idrsys.ailis.fobase.application.dto.response.HolyYearResponse
import kotlinx.coroutines.flow.Flow

interface HolyYearUseCase {
    fun findAll(param: HolyYearSearchParam): Flow<HolyYearResponse>
}
