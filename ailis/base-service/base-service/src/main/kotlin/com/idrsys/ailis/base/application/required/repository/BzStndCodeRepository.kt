package com.idrsys.ailis.base.application.required.repository

import com.idrsys.ailis.base.application.dto.request.bzstnd.BzStndCodeSearchParam
import com.idrsys.ailis.base.domain.model.BzStndCode
import kotlinx.coroutines.flow.Flow

interface BzStndCodeRepository {
    suspend fun save(bzStndCode: BzStndCode): BzStndCode

    suspend fun findById(cateCd: String): BzStndCode?

    suspend fun existsById(cateCd: String): Boolean

    suspend fun findAll(searchParam: BzStndCodeSearchParam): Flow<BzStndCode>
}