package com.idrsys.ailis.base.application.required.repository

import com.idrsys.ailis.base.application.dto.request.category.CateCodeSearchParam
import com.idrsys.ailis.base.domain.model.CateCode
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface CateCodeCustomRepository {

    suspend fun save(cateCode: CateCode): CateCode

    suspend fun findById(cateCd: String): CateCode?

    suspend fun existsById(cateCd: String): Boolean

    suspend fun findBySearchParam(param: CateCodeSearchParam, pageable: Pageable): Page<CateCode>
}
