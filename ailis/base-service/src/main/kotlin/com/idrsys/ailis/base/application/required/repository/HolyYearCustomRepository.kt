package com.idrsys.ailis.base.application.required.repository

import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearSearchParam
import com.idrsys.ailis.base.domain.model.HolyYear
import kotlinx.coroutines.flow.Flow

interface HolyYearCustomRepository {
    fun findAll(param: HolyYearSearchParam): Flow<HolyYear>
}
