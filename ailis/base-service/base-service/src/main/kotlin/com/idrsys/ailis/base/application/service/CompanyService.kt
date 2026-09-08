
package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.company.CompanyRegisterCommand
import com.idrsys.ailis.base.application.dto.request.company.CompanySearchParam
import com.idrsys.ailis.base.application.dto.request.company.CompanyUpdateCommand
import com.idrsys.ailis.base.application.dto.response.CompanyResponse
import com.idrsys.ailis.base.application.required.repository.CompanyCustomRepository
import com.idrsys.ailis.base.application.usecase.CompanyUseCase
import com.idrsys.ailis.base.shared.mapper.CompanyMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = false)
class CompanyService(
    private val companyRepository: CompanyCustomRepository,
    private val companyMapper: CompanyMapper
) : CompanyUseCase {

    @Transactional(readOnly = true)
    override fun getCompanies(param: CompanySearchParam): Flow<CompanyResponse> {
        return companyRepository.findAllBy(param).map(companyMapper::toResponse)
    }

    override suspend fun registerCompany(command: CompanyRegisterCommand, creator: String): CompanyResponse {
        val now = LocalDateTime.now()
        val company = companyMapper.toDomain(command, creator, now).apply {
            setAsNew()
        }
        val savedCompany = companyRepository.save(company)
        return companyMapper.toResponse(savedCompany)
    }

    override suspend fun updateCompany(compCd: Long, command: CompanyUpdateCommand, updater: String): CompanyResponse {
        val company = companyRepository.findById(compCd) ?: throw Exception("Company not found")
        company.update(command, updater)
        val updatedCompany = companyRepository.save(company)
        return companyMapper.toResponse(updatedCompany)
    }
}
