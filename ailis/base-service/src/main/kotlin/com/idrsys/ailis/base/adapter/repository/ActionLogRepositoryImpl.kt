package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.application.dto.request.actionlog.ActionLogSearchParam
import com.idrsys.ailis.base.application.dto.response.ActionLogResponse
import com.idrsys.ailis.base.application.required.repository.ActionLogCustomRepository
import com.idrsys.ailis.base.domain.model.ActionLog
import com.idrsys.ailis.base.generated.jooq.tables.CcoDept
import com.idrsys.ailis.base.generated.jooq.tables.CcoUser
import com.idrsys.ailis.base.generated.jooq.tables.CsyActionLog
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactive.awaitFirstOrNull
import org.jooq.Condition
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
interface ActionLogDataRepository : CoroutineCrudRepository<ActionLog, Long>

@Repository
class ActionLogRepositoryImpl(
    private val actionLogDataRepository: ActionLogDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : ActionLogCustomRepository {

    private val CSY_ACTION_LOG = CsyActionLog.CSY_ACTION_LOG
    private val CCO_USER = CcoUser.CCO_USER
    private val CCO_DEPT = CcoDept.CCO_DEPT

    override suspend fun save(actionLog: ActionLog): ActionLog {
        return actionLogDataRepository.save(actionLog)
    }

    override suspend fun findBySearchParam(param: ActionLogSearchParam, pageable: Pageable): Page<ActionLogResponse> {
        val conditions = mutableListOf<Condition>()

        param.userNm?.takeIf { it.isNotBlank() }?.let {
            conditions.add(CCO_USER.USER_NM.likeIgnoreCase("%${it}%"))
        }
        param.startDate?.takeIf { it.isNotBlank() }?.let {
            val start = LocalDate.parse(it).atStartOfDay()
            conditions.add(CSY_ACTION_LOG.CREATE_DTIME.greaterOrEqual(start))
        }
        param.endDate?.takeIf { it.isNotBlank() }?.let {
            val endDateTime = LocalDate.parse(it).atTime(23, 59, 59, 999999999)
            conditions.add(CSY_ACTION_LOG.CREATE_DTIME.lessOrEqual(endDateTime))
        }
        param.scrnNm?.takeIf { it.isNotBlank() }?.let {
            conditions.add(CSY_ACTION_LOG.PROGRAM_PATH.likeIgnoreCase("%${it}%"))
        }

        val selectFields = listOf(
            CSY_ACTION_LOG.ACTION_LOG_ID,
            CSY_ACTION_LOG.MENU_ID,
            CSY_ACTION_LOG.PROGRAM_ID,
            CSY_ACTION_LOG.PROGRAM_PATH,
            CSY_ACTION_LOG.API_URL,
            CSY_ACTION_LOG.API_METHOD,
            CSY_ACTION_LOG.REQ_PARAM,
            CSY_ACTION_LOG.ACCESS_IP_ADDR,
            CSY_ACTION_LOG.ACCESS_MAC_ADDR,
            CSY_ACTION_LOG.EVNT_CONT,
            CSY_ACTION_LOG.DOWN_FILE_NM,
            CSY_ACTION_LOG.CREATOR,
            CSY_ACTION_LOG.CREATE_DTIME,
            // CcoUser 조인 필드
            CCO_USER.DEPT_CD.`as`("deptCd"),
            CCO_DEPT.DEPT_NM.`as`("deptNm"),
            CCO_USER.USER_ID.`as`("userId"),
            CCO_USER.USER_NM.`as`("userNm")
        )

        val baseQuery = dslContext.select(selectFields)
            .from(CSY_ACTION_LOG)
            .leftJoin(CCO_USER).on(CSY_ACTION_LOG.CREATOR.eq(CCO_USER.USER_ID))
            .leftJoin(CCO_DEPT).on(CCO_USER.DEPT_CD.eq(CCO_DEPT.DEPT_CD))
            .where(conditions)

        // Total Count Query
        val totalQuery = dslContext.selectCount()
            .from(CSY_ACTION_LOG)
            .leftJoin(CCO_USER).on(CSY_ACTION_LOG.CREATOR.eq(CCO_USER.USER_ID))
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

        // Content Query
        val contentQuery = baseQuery
            .orderBy(CSY_ACTION_LOG.CREATE_DTIME.desc())
            .limit(pageable.pageSize)
            .offset(pageable.offset.toInt())

        var contentStatement = databaseClient.sql(contentQuery.sql)
        contentQuery.bindValues.forEachIndexed { index, value ->
            contentStatement = contentStatement.bind(index, value)
        }

        val content: List<ActionLogResponse> = contentStatement.fetch()
            .all()
            .map { row -> toActionLogResponse(row) }
            .asFlow()
            .toList()

        return PageImpl(content, pageable, total)
    }

    private fun toActionLogResponse(row: Map<String, Any>): ActionLogResponse {
        return ActionLogResponse(
            actionLogId = row["action_log_id"] as Long,
            menuId = row["menu_id"] as Long?,
            programId = row["program_id"] as Long?,
            programPath = row["program_path"] as String?,
            apiUrl = row["api_url"] as String,
            apiMethod = row["api_method"] as String,
            reqParam = row["req_param"] as String?,
            accessIpAddr = row["access_ip_addr"] as String?,
            accessMacAddr = row["access_mac_addr"] as String?,
            evntCont = row["evnt_cont"] as String?,
            downFileNm = row["down_file_nm"] as String?,
            creator = row["creator"] as String,
            createDtime = row["create_dtime"] as LocalDateTime,
            deptCd = row["deptCd"] as String?,
            deptNm = row["deptNm"] as String?,
            userId = row["userId"] as String,
            userNm = row["userNm"] as String?,
            scrnId = row["program_id"]?.toString(),
            scrnNm = row["program_path"] as String?
        )
    }
}
