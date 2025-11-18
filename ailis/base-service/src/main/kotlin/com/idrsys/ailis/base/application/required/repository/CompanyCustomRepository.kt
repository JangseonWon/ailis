
package com.idrsys.ailis.base.application.required.repository

import com.idrsys.ailis.base.application.dto.request.company.CompanySearchParam
import com.idrsys.ailis.base.domain.model.Company
import kotlinx.coroutines.flow.Flow

interface CompanyCustomRepository {
    fun findAllBy(param: CompanySearchParam): Flow<Company>
    suspend fun save(company: Company): Company
    suspend fun findById(compCd: Long): Company?
}
