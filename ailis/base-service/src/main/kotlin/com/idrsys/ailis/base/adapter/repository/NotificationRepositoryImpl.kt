package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.adapter.persistence.mapper.toNotification
import com.idrsys.ailis.base.application.dto.request.notification.NotificationSearchParam
import com.idrsys.ailis.base.application.required.repository.NotificationCustomRepository
import com.idrsys.ailis.base.domain.model.Notification
import com.idrsys.ailis.base.generated.jooq.Tables.CCO_NOTI
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitSingle
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.Query
import org.jooq.impl.DSL
import org.springframework.data.domain.Pageable
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.time.LocalDateTime

@Repository
interface NotificationDataRepository : CoroutineCrudRepository<Notification, Long>

@Repository
class NotificationRepositoryImpl(
    private val notificationDataRepository: NotificationDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : NotificationCustomRepository {

    override suspend fun save(notification: Notification): Notification {
        return notificationDataRepository.save(notification)
    }

    override suspend fun findById(id: Long): Notification? {
        return notificationDataRepository.findById(id)
    }

    override suspend fun countNotifications(searchParam: NotificationSearchParam): Long {
        val conditions = buildConditions(searchParam)
        val query = dslContext.selectCount()
            .from(CCO_NOTI)
            .where(conditions)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.get(0, java.lang.Long::class.java)!!.toLong() }
            .one()
            .awaitSingle()
    }

    override fun findNotifications(searchParam: NotificationSearchParam, pageable: Pageable): Flow<Notification> {
        val conditions = buildConditions(searchParam)

        val query = dslContext.selectFrom(CCO_NOTI)
            .where(conditions)
            .orderBy(CCO_NOTI.NOTI_ID.asc())
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toNotification() }
            .all()
            .asFlow()
    }

    private fun applyPaging(q: org.jooq.SelectLimitStep<out org.jooq.Record>, pageable: Pageable): Query {
        if(pageable.isUnpaged) return q
        else return q.limit(pageable.pageSize).offset(pageable.offset)
    }
        /* ModifyByWJS 20251028 , Front의 검색조건은 등록일, 하지만 백엔드 where은 putupDT여서 변경 */
    private fun buildConditions(param: NotificationSearchParam): List<Condition> {
        val conds = mutableListOf<Condition>()

        param.notiTypeCd?.takeIf { it.isNotBlank() }?.let { conds += CCO_NOTI.NOTI_TYPE_CD.eq(it) }
        param.putupYn?.let { conds += CCO_NOTI.PUTUP_YN.eq(it) }
        param.popNotiYn?.let { conds += CCO_NOTI.POP_NOTI_YN.eq(it) }
        param.creator?.takeIf { it.isNotBlank() }?.let { conds += CCO_NOTI.CREATOR.eq(it) }
        param.useYn?.let { conds += CCO_NOTI.USE_YN.eq(it) }
        param.notiTitle?.takeIf { it.isNotBlank() }?.let { conds += CCO_NOTI.NOTI_TITLE.containsIgnoreCase(it) }

        val fromLdt: LocalDateTime? = when (val s = param.startDate) {
            is LocalDate -> s.atStartOfDay()
            else -> null
        }
        val toLdtExclusive: LocalDateTime? = when (val e = param.endDate) {
            is LocalDate -> e.plusDays(1).atStartOfDay()
            else -> null
        }

        fromLdt?.let { conds += CCO_NOTI.CREATE_DTIME.ge(it) }
        toLdtExclusive?.let { end ->
            conds += CCO_NOTI.CREATE_DTIME.lt(end)
        }

        if (fromLdt != null && toLdtExclusive != null && fromLdt >= toLdtExclusive) {
            conds += DSL.falseCondition()
        }

        return conds
    }
}

