package com.idrsys.ailis.req.application.required.repository.linkInfo

import com.idrsys.ailis.req.application.dto.query.LinkInfoListInfo
import com.idrsys.ailis.req.application.dto.request.linkInfo.LinkInfoSearchParam
import org.springframework.data.domain.Pageable

interface LinkInfoCustomRepository {
    suspend fun countLinkInfos(searchParam: LinkInfoSearchParam): Long
    suspend fun findLinkInfos(searchParam: LinkInfoSearchParam, pageable: Pageable): List<LinkInfoListInfo>
}
