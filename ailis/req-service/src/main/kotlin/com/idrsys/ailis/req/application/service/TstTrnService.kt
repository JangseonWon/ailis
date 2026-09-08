package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.tstTrn.TstTrnSearchParam
import com.idrsys.ailis.req.application.dto.response.TstTrnListResponse
import com.idrsys.ailis.req.application.usecase.TstTrnUseCase
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class TstTrnService(
    // TODO: Inject TstTrnCustomRepository when created
    // TODO: Inject TstTrnMapper when created
) : TstTrnUseCase {
    override suspend fun getTstTrnPage(searchParam: TstTrnSearchParam, pageable: Pageable): Page<TstTrnListResponse> {
        // TODO: Implement after creating TstTrnCustomRepository and TstTrnMapper
        return PageImpl(emptyList(), pageable, 0)
    }
}
