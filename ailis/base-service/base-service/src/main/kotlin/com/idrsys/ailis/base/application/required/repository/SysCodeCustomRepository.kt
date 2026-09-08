package com.idrsys.ailis.base.application.required.repository

import com.idrsys.ailis.base.application.dto.request.system.SysCodeAutoCompleteParam
import com.idrsys.ailis.base.application.dto.request.system.SysCodeSearchParam
import com.idrsys.ailis.base.application.dto.response.SysCodeAutoCompleteResponse
import com.idrsys.ailis.base.domain.model.SysCode
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface SysCodeCustomRepository {

    suspend fun save(sysCode: SysCode): SysCode

    suspend fun findById(sysCd: String): SysCode?

    suspend fun existsById(sysCd: String): Boolean

    suspend fun findBySearchParam(param: SysCodeSearchParam, pageable: Pageable): Page<SysCode>

    suspend fun findByCateCode(cateCd: String, pageable: Pageable): Page<SysCode>

    suspend fun findByCateCds(cateCds: List<String>): List<SysCode>

    fun autoCompleteSysCodes(cateCd: String, param: SysCodeAutoCompleteParam): Flow<SysCodeAutoCompleteResponse>
}
