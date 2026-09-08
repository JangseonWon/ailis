package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.linkInfo.LinkInfoSearchParam
import com.idrsys.ailis.req.application.dto.response.LinkInfoListResponse
import com.idrsys.ailis.req.application.required.repository.linkInfo.LinkInfoCustomRepository
import com.idrsys.ailis.req.application.usecase.LinkInfoUseCase
import com.idrsys.ailis.req.shared.mapper.LinkInfoMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class LinkInfoService(
    private val linkInfoCustomRepository: LinkInfoCustomRepository,
    private val linkInfoMapper: LinkInfoMapper
) : LinkInfoUseCase {
    override suspend fun getLinkInfoPage(searchParam: LinkInfoSearchParam, pageable: Pageable): Page<LinkInfoListResponse> {
        // Count total records
        val total = linkInfoCustomRepository.countLinkInfos(searchParam)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        // Fetch paginated data
        val linkInfos = linkInfoCustomRepository.findLinkInfos(searchParam, pageable)

        // Map to response and return PageImpl
        return PageImpl(
            linkInfos.map(linkInfoMapper::toListResponse),
            pageable,
            total
        )
    }
}
