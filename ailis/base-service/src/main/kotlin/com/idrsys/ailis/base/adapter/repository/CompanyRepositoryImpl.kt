
package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.adapter.persistence.mapper.toCompany
import com.idrsys.ailis.base.application.dto.request.company.CompanySearchParam
import com.idrsys.ailis.base.application.required.repository.CompanyCustomRepository
import com.idrsys.ailis.base.domain.model.Company
import com.idrsys.ailis.base.generated.jooq.tables.CcoCompany.CCO_COMPANY
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import org.jooq.Condition
import org.jooq.DSLContext
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
interface CompanyDataRepository : CoroutineCrudRepository<Company, Long>

@Repository
class CompanyRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient,
    private val companyDataRepository: CompanyDataRepository
) : CompanyCustomRepository {

    override fun findAllBy(param: CompanySearchParam): Flow<Company> {
        val conditions = mutableListOf<Condition>()
        param.compNm?.let { conditions.add(CCO_COMPANY.COMP_NM.likeIgnoreCase("%${it.trim()}%")) }
        param.useYn?.let { conditions.add(CCO_COMPANY.USE_YN.eq(it)) }

        val query = dslContext.selectFrom(CCO_COMPANY)
            .where(conditions)

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        return statement
            .map { row, _ -> row.toCompany() }
            .all()
            .asFlow()
    }

    override suspend fun save(company: Company): Company {
        return companyDataRepository.save(company)
    }

    override suspend fun findById(compCd: Long): Company? {
        return companyDataRepository.findById(compCd)
    }
}
