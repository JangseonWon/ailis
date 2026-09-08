package com.idrsys.ailis.fobase.adapter.repository

import com.idrsys.ailis.fobase.adapter.persistence.mapper.toHolyYear
import com.idrsys.ailis.fobase.application.dto.request.holyYear.HolyYearSearchParam
import com.idrsys.ailis.fobase.application.required.repository.HolyYearCustomRepository
import com.idrsys.ailis.fobase.domain.model.HolyYear
import com.idrsys.ailis.fobase.generated.jooq.tables.CsyHolyYear.CSY_HOLY_YEAR
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import org.jooq.Condition
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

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
            .orderBy(CSY_HOLY_YEAR.HOLY_DT.asc())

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
