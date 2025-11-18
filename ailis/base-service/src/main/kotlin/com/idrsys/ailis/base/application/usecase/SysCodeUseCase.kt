package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.system.SysCodeRegisterCommand
import com.idrsys.ailis.base.application.dto.request.system.SysCodeSearchParam
import com.idrsys.ailis.base.application.dto.request.system.SysCodeUpdateCommand
import com.idrsys.ailis.base.application.dto.response.SysCodeResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface SysCodeUseCase {

    suspend fun searchSysCodes(searchParam: SysCodeSearchParam, pageable: Pageable): Page<SysCodeResponse>

    suspend fun registerSysCode(command: SysCodeRegisterCommand, creator: String): SysCodeResponse

    suspend fun updateSysCode(cd: String, command: SysCodeUpdateCommand, updater: String): SysCodeResponse

    suspend fun searchChildrenSysCodes(cateCds: List<String>): Map<String, List<SysCodeResponse>>
}