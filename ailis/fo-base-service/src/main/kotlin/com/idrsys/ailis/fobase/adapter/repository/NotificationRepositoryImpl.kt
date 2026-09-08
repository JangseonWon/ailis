package com.idrsys.ailis.fobase.adapter.repository

import com.idrsys.ailis.fobase.adapter.persistence.mapper.toNotification
import com.idrsys.ailis.fobase.application.dto.request.notification.NotificationSearchParam
import com.idrsys.ailis.fobase.application.required.repository.NotificationCustomRepository
import com.idrsys.ailis.fobase.domain.model.Notification
import com.idrsys.ailis.fobase.generated.jooq.tables.CcoNoti.CCO_NOTI
import com.idrsys.ailis.fobase.generated.jooq.tables.CcoNotiTarget.CCO_NOTI_TARGET
import com.idrsys.ailis.fobase.generated.jooq.tables.CcoUser.CCO_USER
import com.idrsys.ailis.fobase.generated.jooq.tables.CcoDept.CCO_DEPT
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.Query
import org.springframework.data.domain.Pageable
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.time.LocalDate

@Repository
class NotificationRepositoryImpl(
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient,
) : NotificationCustomRepository {

    override suspend fun count(searchParam: NotificationSearchParam, notiTargetCds: List<String>): Long {
        val conditions = buildConditions(searchParam, notiTargetCds)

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

    override fun findAll(
        searchParam: NotificationSearchParam,
        notiTargetCds: List<String>,
        pageable: Pageable,
    ): Flow<Notification> {
        val conditions = buildConditions(searchParam, notiTargetCds)

        val query = dslContext
            .select(CCO_NOTI.asterisk(), CCO_USER.USER_NM, CCO_DEPT.DEPT_NM)
            .from(CCO_NOTI)
            .leftJoin(CCO_USER).on(CCO_USER.USER_ID.eq(CCO_NOTI.CREATOR))
            .leftJoin(CCO_DEPT).on(CCO_DEPT.DEPT_CD.eq(CCO_USER.DEPT_CD))
            .where(conditions)
            .orderBy(CCO_NOTI.CREATE_DTIME.desc())
            .let { applyPaging(it, pageable) }

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toNotification() }
            .all()
            .asFlow()
    }

    override suspend fun findPopups(notiTargetCds: List<String>): List<Notification> {
        val conditions = visibilityConditions(notiTargetCds) + CCO_NOTI.POP_NOTI_YN.isTrue

        val query = dslContext
            .select(CCO_NOTI.asterisk(), CCO_USER.USER_NM, CCO_DEPT.DEPT_NM)
            .from(CCO_NOTI)
            .leftJoin(CCO_USER).on(CCO_USER.USER_ID.eq(CCO_NOTI.CREATOR))
            .leftJoin(CCO_DEPT).on(CCO_DEPT.DEPT_CD.eq(CCO_USER.DEPT_CD))
            .where(conditions)
            .orderBy(CCO_NOTI.NOTI_ID.desc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toNotification() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findById(notiId: Long, notiTargetCds: List<String>): Notification? {
        val conditions = visibilityConditions(notiTargetCds) + CCO_NOTI.NOTI_ID.eq(notiId)

        val query = dslContext
            .select(CCO_NOTI.asterisk(), CCO_USER.USER_NM, CCO_DEPT.DEPT_NM)
            .from(CCO_NOTI)
            .leftJoin(CCO_USER).on(CCO_USER.USER_ID.eq(CCO_NOTI.CREATOR))
            .leftJoin(CCO_DEPT).on(CCO_DEPT.DEPT_CD.eq(CCO_USER.DEPT_CD))
            .where(conditions)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toNotification() }
            .one()
            .awaitSingleOrNull()
    }

    override suspend fun findPrevById(notiId: Long, notiTargetCds: List<String>): Notification? {
        val conditions = visibilityConditions(notiTargetCds) + CCO_NOTI.NOTI_ID.gt(notiId)

        val query = dslContext
            .select(CCO_NOTI.asterisk(), CCO_USER.USER_NM, CCO_DEPT.DEPT_NM)
            .from(CCO_NOTI)
            .leftJoin(CCO_USER).on(CCO_USER.USER_ID.eq(CCO_NOTI.CREATOR))
            .leftJoin(CCO_DEPT).on(CCO_DEPT.DEPT_CD.eq(CCO_USER.DEPT_CD))
            .where(conditions)
            .orderBy(CCO_NOTI.NOTI_ID.asc())
            .limit(1)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toNotification() }
            .one()
            .awaitSingleOrNull()
    }

    override suspend fun findNextById(notiId: Long, notiTargetCds: List<String>): Notification? {
        val conditions = visibilityConditions(notiTargetCds) + CCO_NOTI.NOTI_ID.lt(notiId)

        val query = dslContext
            .select(CCO_NOTI.asterisk(), CCO_USER.USER_NM, CCO_DEPT.DEPT_NM)
            .from(CCO_NOTI)
            .leftJoin(CCO_USER).on(CCO_USER.USER_ID.eq(CCO_NOTI.CREATOR))
            .leftJoin(CCO_DEPT).on(CCO_DEPT.DEPT_CD.eq(CCO_USER.DEPT_CD))
            .where(conditions)
            .orderBy(CCO_NOTI.NOTI_ID.desc())
            .limit(1)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql
            .map { row, _ -> row.toNotification() }
            .one()
            .awaitSingleOrNull()
    }

    /**
     * 로그인 여부와 무관하게 공통 적용되는 노출 조건: 사용중 + 게시중 + 대상코드 일치(복수 가능) + 오늘이 노출기간 이내.
     * notiTargetCds는 NoticeTargetCode.resolve()가 반환한, 요청자가 볼 수 있는 대상코드 목록이다(로그인 시
     * 회원 코드 + 같은 지역 게스트 코드가 함께 들어온다). 하나라도 일치하면 노출 대상이다.
     *
     * 대상코드가 여러 개(회원+게스트) 들어올 수 있으므로, 한 공지가 그중 두 코드 모두로 태깅되어 있으면
     * innerJoin으로는 같은 공지가 행이 두 번 나온다(count까지 부정확해짐). EXISTS 서브쿼리로 매칭 여부만
     * 확인해 중복을 원천적으로 막는다.
     */
    private fun visibilityConditions(notiTargetCds: List<String>): List<Condition> {
        val today = LocalDate.now()
        return listOf(
            org.jooq.impl.DSL.exists(
                dslContext.selectOne().from(CCO_NOTI_TARGET)
                    .where(CCO_NOTI_TARGET.NOTI_ID.eq(CCO_NOTI.NOTI_ID))
                    .and(CCO_NOTI_TARGET.NOTI_TARGET_CD.`in`(notiTargetCds))
            ),
            CCO_NOTI.PUTUP_YN.isTrue,
            CCO_NOTI.USE_YN.isTrue,
            CCO_NOTI.TOP_PUTUP_START_DT.isNull.or(CCO_NOTI.TOP_PUTUP_START_DT.le(today)),
            CCO_NOTI.TOP_PUTUP_END_DT.isNull.or(CCO_NOTI.TOP_PUTUP_END_DT.ge(today)),
        )
    }

    private fun buildConditions(searchParam: NotificationSearchParam, notiTargetCds: List<String>): List<Condition> {
        val conds = visibilityConditions(notiTargetCds).toMutableList()

        searchParam.notiTitle?.takeIf { it.isNotBlank() }
            ?.let { conds += CCO_NOTI.NOTI_TITLE.likeIgnoreCase("%$it%") }

        searchParam.notiTypeCd?.takeIf { it.isNotBlank() }
            ?.let { conds += CCO_NOTI.NOTI_TYPE_CD.eq(it) }

        searchParam.startDate?.let { conds += CCO_NOTI.CREATE_DTIME.cast(org.jooq.impl.SQLDataType.LOCALDATE).greaterOrEqual(it) }

        searchParam.endDate?.let { conds += CCO_NOTI.CREATE_DTIME.cast(org.jooq.impl.SQLDataType.LOCALDATE).lessOrEqual(it) }

        return conds
    }

    private fun applyPaging(q: org.jooq.SelectLimitStep<out org.jooq.Record>, pageable: Pageable): Query {
        if (pageable.isUnpaged) return q
        return q.limit(pageable.pageSize).offset(pageable.offset)
    }

    /**
     * 조회수 단순 증가(중복 조회 방지 없음, 상세 조회 시마다 +1). read_cnt가 NULL인 기존 데이터를 대비해
     * COALESCE로 0 취급 후 증가시킨다.
     */
    override suspend fun incrementReadCnt(notiId: Long) {
        val query = dslContext.update(CCO_NOTI)
            .set(CCO_NOTI.READ_CNT, org.jooq.impl.DSL.coalesce(CCO_NOTI.READ_CNT, 0).plus(1))
            .where(CCO_NOTI.NOTI_ID.eq(notiId))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        sql.fetch().rowsUpdated().awaitSingle()
    }
}
