package com.idrsys.ailis.base.application.required.repository

import com.idrsys.ailis.base.application.dto.request.holyStnd.HolyStndSearchParam
import com.idrsys.ailis.base.domain.model.HolyStnd
import kotlinx.coroutines.flow.Flow

interface HolyStndCustomRepository {
    fun findAll(param: HolyStndSearchParam): Flow<HolyStnd>
}
