package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.holyStnd.HolyStndSearchParam
import com.idrsys.ailis.base.application.dto.response.HolyStndResponse
import kotlinx.coroutines.flow.Flow

interface HolyStndUseCase {
    fun findAll(param: HolyStndSearchParam): Flow<HolyStndResponse>
}