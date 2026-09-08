package com.idrsys.ailis.fobase.application.required.repository

import com.idrsys.ailis.fobase.application.dto.request.holyYear.HolyYearSearchParam
import com.idrsys.ailis.fobase.domain.model.HolyYear
import kotlinx.coroutines.flow.Flow

interface HolyYearCustomRepository {
    fun findAll(param: HolyYearSearchParam): Flow<HolyYear>
}
