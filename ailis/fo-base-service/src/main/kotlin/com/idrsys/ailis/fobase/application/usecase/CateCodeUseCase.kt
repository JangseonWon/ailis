package com.idrsys.ailis.fobase.application.usecase

import com.idrsys.ailis.fobase.application.dto.request.category.CateCodeRegisterCommand
import com.idrsys.ailis.fobase.application.dto.request.category.CateCodeSearchParam
import com.idrsys.ailis.fobase.application.dto.request.category.CateCodeUpdateCommand
import com.idrsys.ailis.fobase.application.dto.response.CateCodeResponse
import com.idrsys.ailis.fobase.application.dto.response.SysCodeResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface CateCodeUseCase {
    suspend fun searchCateCodes(searchParam: CateCodeSearchParam, pageable: Pageable): Page<CateCodeResponse>

    suspend fun registerCateCode(command: CateCodeRegisterCommand, creator: String): CateCodeResponse

    suspend fun updateCateCode(cateCd: String, command: CateCodeUpdateCommand, updater: String): CateCodeResponse

    suspend fun searchCateSubCodes(cateCd: String, pageable: Pageable): Page<SysCodeResponse>
}