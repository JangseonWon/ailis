package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.adapter.persistence.mapper.toNoticeTarget
import com.idrsys.ailis.base.application.required.repository.NoticeTargetCustomRepository
import com.idrsys.ailis.base.domain.model.NoticeTarget
import com.idrsys.ailis.base.generated.jooq.Tables.CCO_NOTI_TARGET
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitSingle
import kotlinx.coroutines.reactive.awaitSingleOrNull
import org.jooq.DSLContext
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository

@Repository
interface NoticeTargetDataRepository : CoroutineCrudRepository<NoticeTarget, String>

@Repository
class NoticeTargetRepositoryImpl(
    private val noticeTargetDataRepository: NoticeTargetDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : NoticeTargetCustomRepository {

    override suspend fun save(noticeTarget: NoticeTarget): NoticeTarget {
        return noticeTargetDataRepository.save(noticeTarget)
    }

    override fun findByNotiId(notiId: Long): Flow<NoticeTarget> {
        val query = dslContext.selectFrom(CCO_NOTI_TARGET)
            .where(CCO_NOTI_TARGET.NOTI_ID.eq(notiId))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toNoticeTarget() }
            .all()
            .asFlow()
    }

    override suspend fun deleteByNotiId(notiId: Long) {
        val query = dslContext.deleteFrom(CCO_NOTI_TARGET)
            .where(CCO_NOTI_TARGET.NOTI_ID.eq(notiId))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        sql.fetch().rowsUpdated().awaitSingle()
    }
}
