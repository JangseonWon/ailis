package com.idrsys.ailis.actionlog.application.service

import com.idrsys.ailis.actionlog.application.dto.ActionLogRecord
import com.idrsys.ailis.actionlog.application.dto.EnrichedActionLog
import com.idrsys.ailis.actionlog.application.required.external.ActionLogIndexPort
import com.idrsys.ailis.actionlog.application.required.external.UserPort
import com.idrsys.ailis.actionlog.infrastructure.config.AppConfig
import com.idrsys.ailis.actionlog.infrastructure.metrics.ActionLogMetrics
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.delay
import org.springframework.stereotype.Service

@Service
class ActionLogIndexService(
    private val userPort: UserPort,
    private val actionLogIndexPort: ActionLogIndexPort,
    private val resilienceProperties: AppConfig.ResilienceProperties,
    private val metrics: ActionLogMetrics,
) {
    private val log = KotlinLogging.logger {}

    /**
     * 배치 하나를 enrich해서 ES에 색인한다.
     *
     * 호출 자체가 실패하면(ES 접속 불가, 서킷 열림 등) 예외가 그대로 올라간다.
     * 호출부(Consumer)가 ack하지 않으므로 배치는 재전달되고, 이름/부서가 빈 문서를 남기는 일은 없다.
     */
    suspend fun index(actionLogs: List<ActionLogRecord>) {
        if (actionLogs.isEmpty()) return

        val enriched = enrich(actionLogs)

        // 문서 단위로 갈리는 실패는 실패한 것만 다시 보낸다. 배치 대부분은 이미 성공했거나
        // 재전달로 인해 409(이미 존재)로 처리되므로, 재시도 부하는 실패 건수에 비례하는 수준으로 제한된다.
        var pending = enriched
        repeat(MAX_DOCUMENT_ATTEMPTS) { attempt ->
            val result = actionLogIndexPort.bulkIndex(pending)
            val failedIds = result.failures.mapTo(mutableSetOf()) { it.documentId }

            // 재시도 라운드마다 누적한다. 마지막에 한 번만 세면 앞 라운드에서 성공한 문서가 빠진다.
            metrics.recordIndexed(result.succeeded)
            metrics.recordAlreadyExists(result.alreadyExists)

            if (failedIds.isEmpty()) {
                log.debug { "색인 완료: 성공 ${result.succeeded}건, 이미존재 ${result.alreadyExists}건" }
                return
            }

            log.warn {
                "색인 일부 실패(${attempt + 1}/$MAX_DOCUMENT_ATTEMPTS): ${result.failures.size}건 - " +
                    result.failures.take(FAILURE_LOG_LIMIT).joinToString { "${it.documentId}(${it.status}): ${it.reason}" }
            }

            pending = pending.filter { it.documentId in failedIds }

            // 색인 큐 포화처럼 잠시 뒤면 풀리는 실패가 많다. 간격 없이 몰아치면 같은 이유로 또 거절당해,
            // 조금만 기다렸으면 들어갔을 문서까지 상한을 소진하고 버려진다.
            delay(resilienceProperties.documentRetryBackoff.toMillis())
        }

        // 상한을 넘겨도 계속 실패하는 문서는 여기서 버린다. 붙들고 재시도하면 해당 파티션의 offset이
        // 그 지점에서 멈춰 뒤따르는 정상 로그까지 전부 막히기 때문이다(poison message).
        //
        // 여기까지 온 것은 실제 유실이다. 로그 마커만으로는 사람이 열어보기 전에 알 수 없어 지표로도 올린다.
        metrics.recordAbandoned(pending.size)
        pending.forEach { actionLog ->
            log.error {
                "$INDEX_FAILURE_MARKER 재시도 상한 초과로 색인 포기: id=${actionLog.documentId}, " +
                    "creator=${actionLog.event.reqUser}, url=${actionLog.event.requestUrl}, " +
                    "timestamp=${actionLog.event.timestamp}"
            }
        }
    }

    /**
     * 배치에 등장한 사용자만 추려서 base-service에 한 번(또는 청크 수만큼) 조회한 뒤 메모리에서 매칭한다.
     * 메시지 건수가 아니라 distinct 사용자 수가 조회량을 결정하므로, 배치가 커져도 조회는 크게 늘지 않는다.
     */
    internal suspend fun enrich(actionLogs: List<ActionLogRecord>): List<EnrichedActionLog> {
        val userIds = actionLogs.mapTo(mutableSetOf()) { it.event.reqUser }
        val usersById = userPort.findUsersByIds(userIds).associateBy { it.userId }

        return actionLogs.map { record ->
            val user = usersById[record.event.reqUser]
            EnrichedActionLog(
                partition = record.partition,
                offset = record.offset,
                event = record.event,
                // 퇴사 등으로 cco_user에 없거나, 미인증 요청이라 reqUser가 "UNKNOWN"인 경우가 있다.
                // 이름은 "모른다"는 표시가 필요하지만 부서는 애초에 없는 정보라 null로 둔다.
                userNm = user?.userNm ?: UNKNOWN_USER_NM,
                deptCd = user?.deptCd,
                deptNm = user?.dept?.deptNm,
            )
        }
    }

    companion object {
        private const val UNKNOWN_USER_NM = "UNKNOWN"

        // 배치 전체가 실패하면 로그가 수백 줄이 되므로 앞부분만 남긴다.
        private const val FAILURE_LOG_LIMIT = 5

        /** 문서 단위 색인 시도 횟수(최초 시도 포함). 상한이 없으면 파티션이 영구히 막힌다. */
        private const val MAX_DOCUMENT_ATTEMPTS = 3

        // 포기한 문서는 모니터링에서 따로 식별/알람할 수 있도록 구분되는 마커를 남긴다.
        private const val INDEX_FAILURE_MARKER = "ACTIONLOG_INDEX_ABANDONED"
    }
}
