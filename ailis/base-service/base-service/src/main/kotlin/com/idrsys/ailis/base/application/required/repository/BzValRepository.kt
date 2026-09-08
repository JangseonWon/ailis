package com.idrsys.ailis.base.application.required.repository

import com.idrsys.ailis.base.application.dto.request.bzval.BzValSearchParam
import com.idrsys.ailis.base.application.dto.response.BzValResponse
import com.idrsys.ailis.base.domain.model.BzVal
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Pageable

interface BzValRepository {

    suspend fun save(bzVal: BzVal): BzVal

    suspend fun findById(bzValId: String): BzVal?

    suspend fun existsById(bzValId: String): Boolean

    fun findByCateCd(cateCd: String): Flow<BzVal>

    fun findAll(searchParam: BzValSearchParam, pageable: Pageable): Flow<BzValResponse>

    suspend fun deleteById(bzValId: String, updater: String): Boolean

    suspend fun count(searchParam: BzValSearchParam): Long
}
