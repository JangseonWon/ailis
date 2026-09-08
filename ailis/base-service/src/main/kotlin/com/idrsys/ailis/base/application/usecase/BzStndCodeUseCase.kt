package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.bzstnd.BzStndCodeRegisterCommand
import com.idrsys.ailis.base.application.dto.request.bzstnd.BzStndCodeSearchParam
import com.idrsys.ailis.base.application.dto.request.bzstnd.BzStndCodeUpdateCommand
import com.idrsys.ailis.base.application.dto.response.BzStndCodeResponse
import com.idrsys.ailis.base.domain.model.BzStndCode
import kotlinx.coroutines.flow.Flow

interface BzStndCodeUseCase {
    suspend fun getBzStndCodeList(searchParam: BzStndCodeSearchParam): Flow<BzStndCode>

    suspend fun registerBzStndCode(command: BzStndCodeRegisterCommand, creator: String): BzStndCodeResponse

    suspend fun updateBzStndCode(cateCd: String, command: BzStndCodeUpdateCommand, updater: String): BzStndCodeResponse
}