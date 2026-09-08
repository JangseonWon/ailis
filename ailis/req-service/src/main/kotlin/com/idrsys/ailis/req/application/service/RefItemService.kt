package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.refItem.RefItemSearchParam
import com.idrsys.ailis.req.application.dto.response.RefItemListResponse
import com.idrsys.ailis.req.application.usecase.RefItemUseCase
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class RefItemService(
    // TODO: Inject RefItemCustomRepository when created
    // TODO: Inject RefItemMapper when created
) : RefItemUseCase {
    override suspend fun getRefItemPage(searchParam: RefItemSearchParam, pageable: Pageable): Page<RefItemListResponse> {
        // TODO: Implement after creating RefItemCustomRepository and RefItemMapper
        return PageImpl(emptyList(), pageable, 0)
    }
}