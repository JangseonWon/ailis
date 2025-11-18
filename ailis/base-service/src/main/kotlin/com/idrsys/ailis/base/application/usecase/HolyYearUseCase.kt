package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearSearchParam
import com.idrsys.ailis.base.application.dto.response.HolyYearResponse
import kotlinx.coroutines.flow.Flow

interface HolyYearUseCase {
    fun findAll(param: HolyYearSearchParam): Flow<HolyYearResponse>
}
