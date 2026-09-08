package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.btsItem.BtsItemSearchParam
import com.idrsys.ailis.req.application.dto.response.BtsItemSimpleResponse

interface BtsItemUseCase {
    suspend fun getBtsItemSimpleList(searchParam: BtsItemSearchParam): List<BtsItemSimpleResponse>
}
