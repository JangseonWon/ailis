package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.application.dto.request.sms.SmsLogSearchParam
import com.idrsys.ailis.base.application.dto.response.SmsLogResponse
import com.idrsys.ailis.base.application.required.repository.SmsLogCustomRepository
import com.idrsys.ailis.base.domain.model.SmsLog
import com.idrsys.ailis.base.generated.jooq.tables.CcoSmsLog
import com.idrsys.ailis.base.generated.jooq.tables.CcoUser
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitFirstOrNull
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.time.LocalDateTime

@Repository
interface SmsLogDataRepository : CoroutineCrudRepository<SmsLog, String>

@Repository
class SmsLogRepositoryImpl(
    private val smsLogDataRepository: SmsLogDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : SmsLogCustomRepository {

    private val CCO_SMS_LOG = CcoSmsLog.CCO_SMS_LOG
    private val CCO_USER = CcoUser.CCO_USER

    override suspend fun save(smsLog: SmsLog): SmsLog {
        return smsLogDataRepository.save(smsLog)
    }

    private fun buildConditions(param: SmsLogSearchParam): List<Condition> {
        val conditions = mutableListOf<Condition>()

        param.patNm?.takeIf { it.isNotBlank() }?.let {
            conditions.add(CCO_SMS_LOG.PAT_NM.likeIgnoreCase("%${it}%"))
        }
        param.custNm?.takeIf { it.isNotBlank() }?.let {
            conditions.add(CCO_SMS_LOG.CUST_NM.likeIgnoreCase("%${it}%"))
        }
        param.smsMsg?.takeIf { it.isNotBlank() }?.let {
            conditions.add(CCO_SMS_LOG.SMS_MSG.likeIgnoreCase("%${it}%"))
        }
        param.sendSuccYn?.let {
            conditions.add(CCO_SMS_LOG.SEND_SUCC_YN.eq(it))
        }
        param.startDate?.takeIf { it.isNotBlank() }?.let {
            val start = LocalDate.parse(it).atStartOfDay()
            conditions.add(CCO_SMS_LOG.CREATE_DTIME.greaterOrEqual(start))
        }
        param.endDate?.takeIf { it.isNotBlank() }?.let {
            val endDateTime = LocalDate.parse(it).atTime(23, 59, 59, 999999999)
            conditions.add(CCO_SMS_LOG.CREATE_DTIME.lessOrEqual(endDateTime))
        }

        return conditions
    }

    override suspend fun findBySearchParam(param: SmsLogSearchParam, pageable: Pageable): Page<SmsLogResponse> {
        val conditions = buildConditions(param)

        val totalQuery = dslContext.selectCount()
            .from(CCO_SMS_LOG)
            .where(conditions)

        var totalStatement = databaseClient.sql(totalQuery.sql)
        totalQuery.bindValues.forEachIndexed { index, value ->
            totalStatement = totalStatement.bind(index, value)
        }

        val total: Long = (totalStatement
            .fetch()
            .one()
            .awaitFirstOrNull()
            ?.get("count") as? Number)?.toLong() ?: 0L

        val contentQuery = dslContext.select(
            CCO_SMS_LOG.SM_LOG_ID,
            CCO_SMS_LOG.SMS_SEND_NO,
            CCO_SMS_LOG.SMS_RECV_NO,
            CCO_SMS_LOG.SMS_MSG,
            CCO_SMS_LOG.TST_REQ_DT,
            CCO_SMS_LOG.TST_REQ_NO,
            CCO_SMS_LOG.PAT_NM,
            CCO_SMS_LOG.CUST_CD,
            CCO_SMS_LOG.CUST_NM,
            CCO_SMS_LOG.SEND_SUCC_YN,
            CCO_SMS_LOG.ERR_MSG,
            DSL.field(DSL.name("atch_file_grup_id"), String::class.java),
            CCO_SMS_LOG.CREATOR,
            CCO_USER.USER_NM,
            CCO_SMS_LOG.CREATE_DTIME,
        )
            .from(CCO_SMS_LOG)
            .leftJoin(CCO_USER).on(CCO_SMS_LOG.CREATOR.eq(CCO_USER.USER_ID))
            .where(conditions)
            .orderBy(CCO_SMS_LOG.CREATE_DTIME.desc())
            .limit(pageable.pageSize)
            .offset(pageable.offset.toInt())

        var contentStatement = databaseClient.sql(contentQuery.sql)
        contentQuery.bindValues.forEachIndexed { index, value ->
            contentStatement = contentStatement.bind(index, value)
        }

        val content: List<SmsLogResponse> = contentStatement.fetch()
            .all()
            .map { row -> toSmsLogResponse(row) }
            .asFlow()
            .toList()

        return PageImpl(content, pageable, total)
    }

    override suspend fun findAllBySearchParam(param: SmsLogSearchParam): List<SmsLogResponse> {
        val conditions = buildConditions(param)

        val contentQuery = dslContext.select(
            CCO_SMS_LOG.SM_LOG_ID,
            CCO_SMS_LOG.SMS_SEND_NO,
            CCO_SMS_LOG.SMS_RECV_NO,
            CCO_SMS_LOG.SMS_MSG,
            CCO_SMS_LOG.TST_REQ_DT,
            CCO_SMS_LOG.TST_REQ_NO,
            CCO_SMS_LOG.PAT_NM,
            CCO_SMS_LOG.CUST_CD,
            CCO_SMS_LOG.CUST_NM,
            CCO_SMS_LOG.SEND_SUCC_YN,
            CCO_SMS_LOG.ERR_MSG,
            DSL.field(DSL.name("atch_file_grup_id"), String::class.java),
            CCO_SMS_LOG.CREATOR,
            CCO_USER.USER_NM,
            CCO_SMS_LOG.CREATE_DTIME,
        )
            .from(CCO_SMS_LOG)
            .leftJoin(CCO_USER).on(CCO_SMS_LOG.CREATOR.eq(CCO_USER.USER_ID))
            .where(conditions)
            .orderBy(CCO_SMS_LOG.CREATE_DTIME.desc())

        var contentStatement = databaseClient.sql(contentQuery.sql)
        contentQuery.bindValues.forEachIndexed { index, value ->
            contentStatement = contentStatement.bind(index, value)
        }

        return contentStatement.fetch()
            .all()
            .map { row -> toSmsLogResponse(row) }
            .asFlow()
            .toList()
    }

    private fun toSmsLogResponse(row: Map<String, Any>): SmsLogResponse {
        return SmsLogResponse(
            smLogId = row["sm_log_id"] as String?,
            smsSendNo = row["sms_send_no"] as String,
            smsRecvNo = row["sms_recv_no"] as String,
            smsMsg = row["sms_msg"] as String?,
            tstReqDt = row["tst_req_dt"] as LocalDate?,
            tstReqNo = (row["tst_req_no"] as? Number)?.toLong(),
            patNm = row["pat_nm"] as String?,
            custCd = row["cust_cd"] as String?,
            custNm = row["cust_nm"] as String?,
            sendSuccYn = row["send_succ_yn"] as? Boolean ?: false,
            errMsg = row["err_msg"] as String?,
            atchFileGrupId = row["atch_file_grup_id"] as String?,
            creator = row["creator"] as String?,
            creatorNm = row["user_nm"] as String?,
            createDtime = row["create_dtime"] as LocalDateTime,
        )
    }
}
