package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.adapter.persistence.mapper.toHolyYear
import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearRegisterCommand
import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearSearchParam
import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearUpdateCommand
import com.idrsys.ailis.base.application.required.repository.HolyYearCustomRepository
import com.idrsys.ailis.base.domain.model.HolyYear
import com.idrsys.ailis.base.generated.jooq.tables.CsyHolyYear.CSY_HOLY_YEAR
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitFirst
import kotlinx.coroutines.reactive.awaitFirstOrNull
import kotlinx.coroutines.reactive.awaitSingle
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.Query
import org.jooq.Record
import org.jooq.SelectLimitStep
import org.springframework.data.domain.Pageable
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
internal class HolyYearRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : HolyYearCustomRepository {

    private fun buildConditions(param: HolyYearSearchParam): List<Condition> {
        val conditions = mutableListOf<Condition>()
        param.applyYear?.let { conditions.add(CSY_HOLY_YEAR.APPLY_YEAR.eq(it)) }
        param.useYn?.let { conditions.add(CSY_HOLY_YEAR.USE_YN.eq(it)) }
        return conditions
    }

    private fun applyPaging(q: SelectLimitStep<out Record>, pageable: Pageable): Query {
        return if (pageable.isUnpaged) q else q.limit(pageable.pageSize).offset(pageable.offset)
    }

    override fun findAll(param: HolyYearSearchParam): Flow<HolyYear> {
        val query = dslContext
            .select(*CSY_HOLY_YEAR.fields())
            .from(CSY_HOLY_YEAR)
            .where(buildConditions(param))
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

    override fun findAllPage(param: HolyYearSearchParam, pageable: Pageable): Flow<HolyYear> {
        val query = dslContext
            .select(*CSY_HOLY_YEAR.fields())
            .from(CSY_HOLY_YEAR)
            .where(buildConditions(param))
            .orderBy(CSY_HOLY_YEAR.HOLY_DT.asc())
            .let { applyPaging(it, pageable) }

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        return statement
            .map { row, _ -> row.toHolyYear() }
            .all()
            .asFlow()
    }

    override suspend fun count(param: HolyYearSearchParam): Long {
        val query = dslContext
            .selectCount()
            .from(CSY_HOLY_YEAR)
            .where(buildConditions(param))

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        return statement
            .map { row, _ -> row.get(0, java.lang.Long::class.java)!!.toLong() }
            .one()
            .awaitSingle()
    }

    override suspend fun findById(holyId: Long): HolyYear? {
        val query = dslContext
            .select(*CSY_HOLY_YEAR.fields())
            .from(CSY_HOLY_YEAR)
            .where(CSY_HOLY_YEAR.HOLY_ID.eq(holyId))

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        return statement
            .map { row, _ -> row.toHolyYear() }
            .one()
            .awaitFirstOrNull()
    }

    override suspend fun register(command: HolyYearRegisterCommand, userId: String): HolyYear {
        val now = LocalDateTime.now()
        val query = dslContext
            .insertInto(
                CSY_HOLY_YEAR,
                CSY_HOLY_YEAR.HOLY_NM,
                CSY_HOLY_YEAR.HOLY_DT,
                CSY_HOLY_YEAR.APPLY_YEAR,
                CSY_HOLY_YEAR.USE_YN,
                CSY_HOLY_YEAR.CREATOR,
                CSY_HOLY_YEAR.CREATE_DTIME,
                CSY_HOLY_YEAR.UPDATER,
                CSY_HOLY_YEAR.UPDATE_DTIME
            )
            .values(
                command.holyNm,
                command.holyDt,
                command.applyYear,
                command.useYn,
                userId,
                now,
                userId,
                now
            )
            .returningResult(*CSY_HOLY_YEAR.fields())

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        return statement
            .map { row, _ -> row.toHolyYear() }
            .one()
            .awaitFirst()
    }

    override suspend fun update(holyId: Long, command: HolyYearUpdateCommand, userId: String): HolyYear? {
        val now = LocalDateTime.now()
        val query = dslContext
            .update(CSY_HOLY_YEAR)
            .set(CSY_HOLY_YEAR.HOLY_NM, command.holyNm)
            .set(CSY_HOLY_YEAR.HOLY_DT, command.holyDt)
            .set(CSY_HOLY_YEAR.APPLY_YEAR, command.applyYear)
            .set(CSY_HOLY_YEAR.USE_YN, command.useYn)
            .set(CSY_HOLY_YEAR.UPDATER, userId)
            .set(CSY_HOLY_YEAR.UPDATE_DTIME, now)
            .where(CSY_HOLY_YEAR.HOLY_ID.eq(holyId))

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        statement.fetch().rowsUpdated().awaitFirst()
        return findById(holyId)
    }

    override suspend fun delete(holyId: Long): Boolean {
        val query = dslContext
            .deleteFrom(CSY_HOLY_YEAR)
            .where(CSY_HOLY_YEAR.HOLY_ID.eq(holyId))

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        return statement.fetch().rowsUpdated().awaitFirst() > 0
    }

    override suspend fun batchInsert(commands: List<HolyYearRegisterCommand>, userId: String): Int {
        if (commands.isEmpty()) return 0

        val now = LocalDateTime.now()
        val query = dslContext
            .insertInto(
                CSY_HOLY_YEAR,
                CSY_HOLY_YEAR.HOLY_NM,
                CSY_HOLY_YEAR.HOLY_DT,
                CSY_HOLY_YEAR.APPLY_YEAR,
                CSY_HOLY_YEAR.USE_YN,
                CSY_HOLY_YEAR.CREATOR,
                CSY_HOLY_YEAR.CREATE_DTIME,
                CSY_HOLY_YEAR.UPDATER,
                CSY_HOLY_YEAR.UPDATE_DTIME
            )
            .apply {
                commands.forEach { cmd ->
                    values(cmd.holyNm, cmd.holyDt, cmd.applyYear, cmd.useYn, userId, now, userId, now)
                }
            }

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value!!)
        }

        return statement.fetch().rowsUpdated().awaitFirst().toInt()
    }
}
