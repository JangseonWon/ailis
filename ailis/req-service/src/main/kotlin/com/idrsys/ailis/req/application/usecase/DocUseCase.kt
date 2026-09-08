package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.doc.DocSearchParam
import com.idrsys.ailis.req.application.dto.response.DocListResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface DocUseCase {
    suspend fun getDocPage(searchParam: DocSearchParam, pageable: Pageable): Page<DocListResponse>
}
