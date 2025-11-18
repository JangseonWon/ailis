package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.application.dto.request.holyStnd.HolyStndSearchParam
import com.idrsys.ailis.base.application.required.repository.HolyStndCustomRepository
import kotlinx.coroutines.flow.Flow
import org.jooq.Condition
import org.jooq.DSLContext
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import com.idrsys.ailis.base.domain.model.HolyStnd
import com.idrsys.ailis.base.generated.jooq.tables.CsyHolyStnd.CSY_HOLY_STND
import com.idrsys.ailis.base.adapter.persistence.mapper.toHolyStnd
import kotlinx.coroutines.reactive.asFlow


@Repository
class HolyStndRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : HolyStndCustomRepository {

    override fun findAll(param: HolyStndSearchParam): Flow<HolyStnd> {
        val conditions = mutableListOf<Condition>()
        param.useYn?.let { conditions.add(CSY_HOLY_STND.USE_YN.eq(it)) }

        val query = dslContext
            .select(*CSY_HOLY_STND.fields())
            .from(CSY_HOLY_STND)
            .where(conditions)

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!) 
        }

        return statement
            .map { row, _ -> row.toHolyStnd() }
            .all()
            .asFlow()
    }
}
