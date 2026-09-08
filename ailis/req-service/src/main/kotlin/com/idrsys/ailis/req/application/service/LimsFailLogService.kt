package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.inner.LimsFailLogSaveCommand
import com.idrsys.ailis.req.application.dto.request.limsFail.LimsFailLogSearchParam
import com.idrsys.ailis.req.application.dto.request.limsFail.LimsFailRetryCommand
import com.idrsys.ailis.req.application.dto.request.limsFail.LimsFailRetryItem
import com.idrsys.ailis.req.application.dto.response.LimsFailLogResponse
import com.idrsys.ailis.req.application.required.external.DataCollServicePort
import com.idrsys.ailis.req.application.required.repository.limsFail.TbsLimsSendFailCustomRepository
import com.idrsys.ailis.req.application.required.repository.limsFail.TbsLimsSendFailRepository
import com.idrsys.ailis.req.application.usecase.LimsFailLogUseCase
import com.idrsys.ailis.req.domain.model.TbsLimsSendFail
import io.github.oshai.kotlinlogging.KotlinLogging
import io.r2dbc.postgresql.codec.Json
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
class LimsFailLogService(
    private val tbsLimsSendFailRepository: TbsLimsSendFailRepository,
    private val tbsLimsSendFailCustomRepository: TbsLimsSendFailCustomRepository,
    private val dataCollServicePort: DataCollServicePort
) : LimsFailLogUseCase {

    private val log = KotlinLogging.logger {}

    @Transactional
    override suspend fun saveLimsFailLogs(commands: List<LimsFailLogSaveCommand>) {
        if (commands.isEmpty()) return
        val now = LocalDateTime.now()
        val fails = commands.map { cmd ->
            TbsLimsSendFail(
                limsFailId = null,
                tstItemId = cmd.tstItemId,
                tstReqDt = cmd.tstReqDt,
                tstReqNo = cmd.tstReqNo,
                tstCd = cmd.tstCd,
                sendJson = cmd.sendJson,
                errorResponse = cmd.errorResponse,
                httpStatus = cmd.httpStatus,
                nullFields = cmd.nullFields?.let { Json.of(it) },
                resolvedYn = false,
                creator = "BATCH",
                createDtime = now,
                updater = "BATCH",
                updateDtime = now
            )
        }
        tbsLimsSendFailRepository.saveAll(fails)
    }

    @Transactional(readOnly = true)
    override suspend fun getLimsFailLogPage(
        param: LimsFailLogSearchParam,
        pageable: Pageable
    ): Page<LimsFailLogResponse> {
        val total = tbsLimsSendFailCustomRepository.countLimsFailLogs(param)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        val items = tbsLimsSendFailCustomRepository.findLimsFailLogs(param, pageable)
        return PageImpl(items, pageable, total)
    }

    @Transactional(readOnly = true)
    override suspend fun countUnresolvedByReqDt(startReqDt: String, endReqDt: String): Long {
        return tbsLimsSendFailCustomRepository.countUnresolvedByReqDt(startReqDt, endReqDt)
    }

    @Transactional
    override suspend fun retryLimsFailLogs(command: LimsFailRetryCommand) {
        val failLogs = if (command.limsFailIds.isNotEmpty()) {
            tbsLimsSendFailCustomRepository.findLimsFailLogInfosByIds(command.limsFailIds)
        } else {
            val start = command.startReqDt ?: throw IllegalArgumentException("startReqDt 필수")
            val end = command.endReqDt ?: throw IllegalArgumentException("endReqDt 필수")
            tbsLimsSendFailCustomRepository.findLimsFailLogInfosByReqDt(start, end)
        }

        if (failLogs.isEmpty()) {
            log.info { "재전송 대상 없음" }
            return
        }

        val limsFailIds = failLogs.map { it.limsFailId }

        // 기존 실패 row 선(先) resolved_yn = true (재전송 시도로 처리된 것으로 마킹)
        tbsLimsSendFailCustomRepository.updateResolvedYn(limsFailIds, true)

        // tstItemId만 전달 (sendJson 미사용 — data-coll-service가 최신 데이터로 신규 빌드)
        val retryItems = failLogs.map { LimsFailRetryItem(tstItemId = it.tstItemId) }
        dataCollServicePort.retryLimsFail(retryItems)

        log.info { "LIMS 재전송 요청 완료: ${retryItems.size}건" }
    }
}
