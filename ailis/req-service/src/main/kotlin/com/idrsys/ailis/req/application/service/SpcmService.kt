package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.spcm.SpcmSearchParam
import com.idrsys.ailis.req.application.dto.response.SpcmListResponse
import com.idrsys.ailis.req.application.usecase.SpcmUseCase
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class SpcmService(
    // TODO: Inject SpcmCustomRepository when created
    // TODO: Inject SpcmMapper when created
) : SpcmUseCase {
    override suspend fun getSpcmPage(searchParam: SpcmSearchParam, pageable: Pageable): Page<SpcmListResponse> {
        // TODO: Implement after creating SpcmCustomRepository and SpcmMapper
        return PageImpl(emptyList(), pageable, 0)
    }
}