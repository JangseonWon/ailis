package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.application.dto.request.smsEmailTmplMgmt.SmsEmailTmplMgmtSearchParam
import com.idrsys.ailis.base.application.required.repository.SmsEmailTmplMgmtRepository
import com.idrsys.ailis.base.domain.model.SmsEmailTmplMgmt
import com.idrsys.ailis.base.generated.jooq.tables.CsySmsEmailTmplMgmt.CSY_SMS_EMAIL_TMPL_MGMT
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitFirstOrNull
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.springframework.data.domain.Pageable
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDateTime

@Repository
interface SmsEmailTmplMgmtDataRepository : CoroutineCrudRepository<SmsEmailTmplMgmt, Long>

@Repository
class SmsEmailTmplMgmtRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient,
    private val dataRepository: SmsEmailTmplMgmtDataRepository
) : SmsEmailTmplMgmtRepository {

    override fun findAll(param: SmsEmailTmplMgmtSearchParam, pageable: Pageable): Flow<SmsEmailTmplMgmt> {
        val isSearchParamEmpty = param.tmplDivCd.isNullOrBlank() && param.useYn == null

        val query = if(isSearchParamEmpty) {
            dslContext.selectFrom(CSY_SMS_EMAIL_TMPL_MGMT)
                .orderBy(CSY_SMS_EMAIL_TMPL_MGMT.TMPL_ID.desc())
                .limit(pageable.pageSize)
                .offset(pageable.offset)
        } else {
            val conditions = mutableListOf<Condition>()
            param.tmplDivCd?.let { conditions.add(CSY_SMS_EMAIL_TMPL_MGMT.TMPL_DIV_CD.eq(it)) }
            param.useYn?.let { conditions.add(CSY_SMS_EMAIL_TMPL_MGMT.USE_YN.eq(it)) }

            dslContext.selectFrom(CSY_SMS_EMAIL_TMPL_MGMT)
                .where(conditions)
                .orderBy(CSY_SMS_EMAIL_TMPL_MGMT.TMPL_ID.desc())
                .limit(pageable.pageSize)
                .offset(pageable.offset)
        }

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value)
        }

        return statement
            .fetch()
            .all()
            .map { row -> toSmsEmailTmplMgmt(row) }
            .asFlow()
    }

    override suspend fun count(param: SmsEmailTmplMgmtSearchParam): Long {
        val conditions = mutableListOf<Condition>()
        param.tmplDivCd?.let { conditions.add(CSY_SMS_EMAIL_TMPL_MGMT.TMPL_DIV_CD.eq(it)) }
        param.useYn?.let { conditions.add(CSY_SMS_EMAIL_TMPL_MGMT.USE_YN.eq(it)) }

        val query = dslContext.select(DSL.count())
            .from(CSY_SMS_EMAIL_TMPL_MGMT)
            .let { if (conditions.isEmpty()) it else it.where(conditions) }

        var statement = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value)
        }

        return statement
            .map { row -> row.get(0, Long::class.java)!! }
            .one()
            .awaitFirstOrNull() ?: 0L
    }

    override suspend fun save(smsEmailTmplMgmt: SmsEmailTmplMgmt): SmsEmailTmplMgmt {
        return dataRepository.save(smsEmailTmplMgmt)
    }

    override suspend fun findById(tmplId: Long): SmsEmailTmplMgmt? {
        return dataRepository.findById(tmplId)
    }

    override suspend fun deleteById(tmplId: Long) {
        dataRepository.deleteById(tmplId)
    }

    private fun toSmsEmailTmplMgmt(row: Map<String, Any>): SmsEmailTmplMgmt {
        return SmsEmailTmplMgmt(
            tmplId = (row["tmpl_id"] as Number).toLong(),
            tmplDivCd = row["tmpl_div_cd"] as String?,
            tmplTitle = row["tmpl_title"] as String?,
            tmplCont = row["tmpl_cont"] as String?,
            useYn = row["use_yn"] as Boolean,
            creator = row["creator"] as String,
            createDtime = row["create_dtime"] as LocalDateTime,
            updater = row["updater"] as String,
            updateDtime = row["update_dtime"] as LocalDateTime
        )
    }
}
