package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.tstTrn.TstTrnSearchParam
import com.idrsys.ailis.req.application.dto.response.TstTrnListResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface TstTrnUseCase {
    suspend fun getTstTrnPage(searchParam: TstTrnSearchParam, pageable: Pageable): Page<TstTrnListResponse>
}
