package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.doc.DocSearchParam
import com.idrsys.ailis.req.application.dto.response.DocListResponse
import com.idrsys.ailis.req.application.usecase.DocUseCase
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = true)
class DocService(
    // TODO: Inject DocCustomRepository when created
    // TODO: Inject DocMapper when created
) : DocUseCase {
    override suspend fun getDocPage(searchParam: DocSearchParam, pageable: Pageable): Page<DocListResponse> {
        // TODO: Implement after creating DocCustomRepository and DocMapper
        return PageImpl(emptyList(), pageable, 0)
    }
}
