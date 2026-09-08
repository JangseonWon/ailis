package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.spcm.SpcmSearchParam
import com.idrsys.ailis.req.application.dto.response.SpcmListResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface SpcmUseCase {
    suspend fun getSpcmPage(searchParam: SpcmSearchParam, pageable: Pageable): Page<SpcmListResponse>
}
