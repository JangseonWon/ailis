package com.idrsys.ailis.fobase.application.usecase

import com.idrsys.ailis.fobase.application.dto.request.system.SysCodeAutoCompleteParam
import com.idrsys.ailis.fobase.application.dto.request.system.SysCodeRegisterCommand
import com.idrsys.ailis.fobase.application.dto.request.system.SysCodeSearchParam
import com.idrsys.ailis.fobase.application.dto.request.system.SysCodeUpdateCommand
import com.idrsys.ailis.fobase.application.dto.response.SysCodeAutoCompleteResponse
import com.idrsys.ailis.fobase.application.dto.response.SysCodeResponse
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface SysCodeUseCase {

    suspend fun searchSysCodes(searchParam: SysCodeSearchParam, pageable: Pageable): Page<SysCodeResponse>

    suspend fun registerSysCode(command: SysCodeRegisterCommand, creator: String): SysCodeResponse

    suspend fun updateSysCode(cd: String, command: SysCodeUpdateCommand, updater: String): SysCodeResponse

    suspend fun searchChildrenSysCodes(cateCds: List<String>): Map<String, List<SysCodeResponse>>

    fun autoCompleteSysCodes(cateCd: String, param: SysCodeAutoCompleteParam): Flow<SysCodeAutoCompleteResponse>
}