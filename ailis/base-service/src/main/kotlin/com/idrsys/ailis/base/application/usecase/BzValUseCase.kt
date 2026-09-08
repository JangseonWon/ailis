package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.bzval.BzValCreateCommand
import com.idrsys.ailis.base.application.dto.request.bzval.BzValSearchParam
import com.idrsys.ailis.base.application.dto.request.bzval.BzValUpdateCommand
import com.idrsys.ailis.base.application.dto.response.BzValResponse
import com.idrsys.ailis.base.domain.model.BzVal
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface BzValUseCase {

    suspend fun getBzValList(searchParam: BzValSearchParam, pageable: Pageable): Page<BzValResponse>

    suspend fun getBzValById(bzValId: String): BzVal?

    suspend fun createBzVal(command: BzValCreateCommand, creator: String): BzVal

    suspend fun updateBzVal(bzValId: String, command: BzValUpdateCommand, updater: String): BzVal

    suspend fun deleteBzVal(bzValId: String, updater: String): Boolean

    suspend fun countBzVal(searchParam: BzValSearchParam): Long

    fun getBzValByCateCd(cateCd: String): Flow<BzVal>
}
