package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.application.dto.request.userNotification.UserNotificationSearchParam
import com.idrsys.ailis.base.application.required.repository.UserNotificationCustomRepository
import com.idrsys.ailis.base.domain.model.UserNotification
import com.idrsys.ailis.base.generated.jooq.Tables.CCO_USER_NTCN
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitFirstOrNull
import org.jooq.DSLContext
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate
import java.time.LocalDateTime

@Repository
interface UserNotificationDataRepository : CoroutineCrudRepository<UserNotification, Long>

@Repository
class UserNotificationRepositoryImpl(
    private val userNotificationDataRepository: UserNotificationDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : UserNotificationCustomRepository {
    override suspend fun save(userNotification: UserNotification): UserNotification {
        return userNotificationDataRepository.save(userNotification)
    }

    override suspend fun findById(userNtcnId: Long): UserNotification? {
        return userNotificationDataRepository.findById(userNtcnId)
    }

    override suspend fun findBySearchParam(param: UserNotificationSearchParam, pageable: Pageable, userId: String): Page<UserNotification> {
        val condition = listOfNotNull(
            CCO_USER_NTCN.USER_ID.eq(userId),
            CCO_USER_NTCN.USE_YN.isTrue,
            param.readYn?.let { CCO_USER_NTCN.READ_YN.eq(it) },
            param.creator?.let { CCO_USER_NTCN.CREATOR.eq(it) },
            param.startDate?.takeIf { it.isNotBlank() }?.let {
                val startDateTime = LocalDate.parse(it).atStartOfDay()
                CCO_USER_NTCN.CREATE_DTIME.greaterOrEqual(startDateTime)
            },
            param.endDate?.takeIf { it.isNotBlank() }?.let {
                val endDateTime = LocalDate.parse(it).atTime(23, 59, 59, 999999999)
                CCO_USER_NTCN.CREATE_DTIME.lessOrEqual(endDateTime)
            }
        )

        val totalQuery = dslContext
            .selectCount()
            .from(CCO_USER_NTCN)
            .where(condition)

        @Suppress("SqlSourceToSinkFlow")
        var totalStatement = databaseClient.sql(totalQuery.sql)
        totalQuery.bindValues.forEachIndexed { index, value ->
            totalStatement = totalStatement.bind(index, value)
        }

        val total: Long = (totalStatement
            .fetch()
            .one()
            .awaitFirstOrNull()
            ?.get("count") as? Number)?.toLong() ?: 0L

        val query = dslContext.selectFrom(CCO_USER_NTCN)
            .where(condition)
            .orderBy(CCO_USER_NTCN.CREATE_DTIME.desc())
            .limit(pageable.pageSize)
            .offset(pageable.offset.toInt())

        var statement = databaseClient.sql(query.sql)

        query.bindValues.forEachIndexed { index, value ->
            statement = statement.bind(index, value)
        }

        val content: List<UserNotification> = statement.fetch()
            .all()
            .map { row -> toNotification(row) }
            .asFlow()
            .toList()

        return PageImpl(content, pageable, total)
    }

    override suspend fun countUnread(userId: String): Long {
        val countQuery = dslContext
            .selectCount()
            .from(CCO_USER_NTCN)
            .where(CCO_USER_NTCN.READ_YN.isFalse)
            .and(CCO_USER_NTCN.USER_ID.eq(userId))

        var countStatement = databaseClient.sql(countQuery.sql)
        countQuery.bindValues.forEachIndexed { index, value ->
            countStatement = countStatement.bind(index, value)
        }

        return (countStatement
            .fetch()
            .one()
            .awaitFirstOrNull()
            ?.get("count") as? Number)?.toLong() ?: 0L
    }

    override suspend fun markAsRead(userNtcnId: Long, userId: String): UserNotification? {
        val notification = userNotificationDataRepository.findById(userNtcnId)?.takeIf { it.userId == userId }
        notification?.read()
        return notification?.let { userNotificationDataRepository.save(it) }
    }

    override suspend fun markAllAsRead(userId: String): Long {
        val updateQuery = dslContext.update(CCO_USER_NTCN)
            .set(CCO_USER_NTCN.READ_YN, true)
            .where(CCO_USER_NTCN.USER_ID.eq(userId))
            .and(CCO_USER_NTCN.READ_YN.isFalse)

        var updateStatement = databaseClient.sql(updateQuery.sql)
        updateQuery.bindValues.forEachIndexed { index, value ->
            updateStatement = updateStatement.bind(index, value)
        }
        return updateStatement.fetch().rowsUpdated().awaitFirstOrNull() ?: 0
    }

    private fun toNotification(row: Map<String, Any>): UserNotification {
        return UserNotification(
            userNtcnId = row["user_ntcn_id"] as Long,
            userId = row["user_id"] as String,
            ntcnType = row["ntcn_type"] as String,
            ntcnTitle = row["ntcn_title"] as String,
            ntcnCont = row["ntcn_cont"] as String,
            ntcnLink = row["ntcn_link"] as String?,
            readYn = row["read_yn"] as Boolean,
            creator = row["creator"] as String,
            createDtime = row["create_dtime"] as LocalDateTime,
            updater = row["updater"] as String,
            updateDtime = row["update_dtime"] as LocalDateTime,
            useYn = row["use_yn"] as Boolean
        )
    }
}