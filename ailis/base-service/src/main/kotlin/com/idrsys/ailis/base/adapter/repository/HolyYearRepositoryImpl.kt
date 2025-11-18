package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearSearchParam
import com.idrsys.ailis.base.application.required.repository.HolyYearCustomRepository
import com.idrsys.ailis.base.domain.model.HolyYear
import kotlinx.coroutines.flow.Flow
import org.springframework.stereotype.Repository
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import com.idrsys.ailis.base.generated.jooq.tables.CsyHolyYear.CSY_HOLY_YEAR
import org.jooq.Condition
import kotlinx.coroutines.reactive.asFlow
import com.idrsys.ailis.base.adapter.persistence.mapper.toHolyYear

@Repository
internal class HolyYearRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : HolyYearCustomRepository {
    override fun findAll(param: HolyYearSearchParam): Flow<HolyYear> {
        val conditions = mutableListOf<Condition>()
        param.applyYear?.let { conditions.add(CSY_HOLY_YEAR.APPLY_YEAR.eq(it)) }
        param.useYn?.let { conditions.add(CSY_HOLY_YEAR.USE_YN.eq(it)) }

        val query = dslContext
            .select(*CSY_HOLY_YEAR.fields())
            .from(CSY_HOLY_YEAR)
            .where(conditions)

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        return statement
            .map { row, _ -> row.toHolyYear() }
            .all()
            .asFlow()
    }
}
