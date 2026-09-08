package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.refItem.RefItemSearchParam
import com.idrsys.ailis.req.application.dto.response.RefItemListResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface RefItemUseCase {
    suspend fun getRefItemPage(searchParam: RefItemSearchParam, pageable: Pageable): Page<RefItemListResponse>
}
