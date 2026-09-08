package com.idrsys.ailis.fobase.application.required.repository

import com.idrsys.ailis.fobase.application.dto.request.category.CateCodeSearchParam
import com.idrsys.ailis.fobase.domain.model.CateCode
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface CateCodeCustomRepository {

    suspend fun save(cateCode: CateCode): CateCode

    suspend fun findById(cateCd: String): CateCode?

    suspend fun existsById(cateCd: String): Boolean

    suspend fun findBySearchParam(param: CateCodeSearchParam, pageable: Pageable): Page<CateCode>
}
