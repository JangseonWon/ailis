package com.idrsys.ailis.req.application.required.repository.tstLinkRst

import com.idrsys.ailis.req.application.dto.query.TstLinkRstInfo
import com.idrsys.ailis.req.application.dto.request.tstLinkRst.TstLinkRstSearchParam

interface TstLinkRstCustomRepository {
    suspend fun findList(searchParam: TstLinkRstSearchParam): List<TstLinkRstInfo>
}
