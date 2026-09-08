package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.tstLinkRst.TstLinkRstSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstLinkRst.TstLinkRstSearchParam
import com.idrsys.ailis.req.application.dto.response.TstLinkRstResponse

interface TstLinkRstInnerUseCase {
    suspend fun save(command: TstLinkRstSaveCommand)
    suspend fun getList(searchParam: TstLinkRstSearchParam): List<TstLinkRstResponse>
}
