
package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.company.CompanyRegisterCommand
import com.idrsys.ailis.base.application.dto.request.company.CompanySearchParam
import com.idrsys.ailis.base.application.dto.request.company.CompanyUpdateCommand
import com.idrsys.ailis.base.application.dto.response.CompanyResponse
import kotlinx.coroutines.flow.Flow

interface CompanyUseCase {
    fun getCompanies(param: CompanySearchParam): Flow<CompanyResponse>
    suspend fun registerCompany(command: CompanyRegisterCommand, creator: String): CompanyResponse
    suspend fun updateCompany(compCd: Long, command: CompanyUpdateCommand, updater: String): CompanyResponse
}
