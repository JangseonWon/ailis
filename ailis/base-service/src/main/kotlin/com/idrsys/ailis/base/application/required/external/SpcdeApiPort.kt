package com.idrsys.ailis.base.application.required.external

import com.idrsys.ailis.base.domain.model.spcde.SpcdeHoliday
import kotlinx.coroutines.flow.Flow

interface SpcdeApiPort {
    fun fetchHolidays(solYear: String): Flow<SpcdeHoliday>
}
