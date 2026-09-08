package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.btsItem.BtsItemSearchParam
import com.idrsys.ailis.req.application.dto.response.BtsItemSimpleResponse
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.application.usecase.BtsItemUseCase
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class BtsItemService(
    private val tstItemCustomRepository: TstItemCustomRepository
) : BtsItemUseCase {

    override suspend fun getBtsItemSimpleList(searchParam: BtsItemSearchParam): List<BtsItemSimpleResponse> {
        return tstItemCustomRepository.findBtsItemSimpleList(searchParam)
    }
}
