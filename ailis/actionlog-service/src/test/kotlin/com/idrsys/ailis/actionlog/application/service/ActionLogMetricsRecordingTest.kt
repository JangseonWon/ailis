package com.idrsys.ailis.actionlog.application.service

import com.idrsys.ailis.actionlog.application.dto.ActionLogEvent
import com.idrsys.ailis.actionlog.application.dto.ActionLogRecord
import com.idrsys.ailis.actionlog.application.dto.BulkIndexResult
import com.idrsys.ailis.actionlog.application.dto.EnrichedActionLog
import com.idrsys.ailis.actionlog.application.dto.UserSummary
import com.idrsys.ailis.actionlog.application.required.external.ActionLogIndexPort
import com.idrsys.ailis.actionlog.application.required.external.UserPort
import com.idrsys.ailis.actionlog.infrastructure.config.AppConfig
import com.idrsys.ailis.actionlog.infrastructure.metrics.ActionLogMetrics
import com.idrsys.ailis.actionlog.infrastructure.metrics.counterValue
import com.idrsys.ailis.actionlog.infrastructure.metrics.metrics
import io.micrometer.core.instrument.simple.SimpleMeterRegistry
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import java.time.LocalDateTime
import kotlin.test.Test

/**
 * 색인 결과가 지표로 실제로 올라가는지 확인한다.
 *
 * 이 지표들이 알람 규칙의 입력이 되므로, 값이 안 오르면 장애가 나도 아무도 모르는 상태가 된다.
 * 로그 마커만 있던 시절과 똑같아지는 셈이라 계측 자체를 검증한다.
 */
class ActionLogMetricsRecordingTest {

    private val resilienceProperties = AppConfig.ResilienceProperties(
        // 재시도 간격을 없애 테스트가 지연되지 않게 한다.
        documentRetryBackoff = java.time.Duration.ZERO,
    )

    private object EmptyUserPort : UserPort {
        override suspend fun findUsersByIds(userIds: Collection<String>): List<UserSummary> = emptyList()
    }

    /** 지정한 개수만큼 성공/409/실패로 나눠 응답하는 가짜 ES. */
    private class StubIndexPort(
        private val succeeded: Int = 0,
        private val alreadyExists: Int = 0,
        private val failEveryTime: Boolean = false,
    ) : ActionLogIndexPort {
        override suspend fun bulkIndex(actionLogs: List<EnrichedActionLog>): BulkIndexResult {
            if (failEveryTime) {
                val failures = actionLogs.map {
                    BulkIndexResult.Failure(it.documentId, 500, "일시 장애")
                }
                return BulkIndexResult(0, 0, failures)
            }
            return BulkIndexResult(succeeded, alreadyExists, emptyList())
        }
    }

    private fun record(offset: Long) = ActionLogRecord(
        partition = 0,
        offset = offset,
        event = ActionLogEvent(
            pageUrl = "/bo/orders",
            requestUrl = "/api/base/orders",
            apiMethod = "GET",
            timestamp = LocalDateTime.parse("2026-08-06T10:00:00"),
            reqUser = "admin01",
        ),
    )

    @Test
    fun `색인 성공 건수가 지표에 올라간다`() = runTest {
        val registry = SimpleMeterRegistry()
        val service = ActionLogIndexService(
            EmptyUserPort,
            StubIndexPort(succeeded = 2),
            resilienceProperties,
            metrics(registry),
        )

        service.index(listOf(record(1), record(2)))

        assertEquals(2.0, registry.counterValue(ActionLogMetrics.INDEXED))
        assertEquals(0.0, registry.counterValue(ActionLogMetrics.ABANDONED), "실패가 없으면 유실도 0이어야 한다")
    }

    @Test
    fun `409로 건너뛴 건수는 성공과 구분해서 센다`() = runTest {
        val registry = SimpleMeterRegistry()
        val service = ActionLogIndexService(
            EmptyUserPort,
            StubIndexPort(succeeded = 1, alreadyExists = 3),
            resilienceProperties,
            metrics(registry),
        )

        service.index(listOf(record(1)))

        // 409는 재전달로 같은 문서를 다시 보낸 정상 상황이라 실패가 아니다.
        // 다만 색인 수와 섞으면 "실제로 새로 쌓인 양"을 알 수 없어 따로 센다.
        assertEquals(1.0, registry.counterValue(ActionLogMetrics.INDEXED))
        assertEquals(3.0, registry.counterValue(ActionLogMetrics.ALREADY_EXISTS))
    }

    @Test
    fun `재시도 상한을 넘겨 버린 문서는 유실 지표로 올라간다`() = runTest {
        val registry = SimpleMeterRegistry()
        val service = ActionLogIndexService(
            EmptyUserPort,
            StubIndexPort(failEveryTime = true),
            resilienceProperties,
            metrics(registry),
        )

        service.index(listOf(record(1), record(2)))

        // 이 값이 0보다 커지는 순간이 알람을 띄워야 하는 시점이다.
        assertEquals(2.0, registry.counterValue(ActionLogMetrics.ABANDONED))
        assertEquals(0.0, registry.counterValue(ActionLogMetrics.INDEXED))
    }

    @Test
    fun `빈 배치는 아무 지표도 건드리지 않는다`() = runTest {
        val registry = SimpleMeterRegistry()
        val service = ActionLogIndexService(
            EmptyUserPort,
            StubIndexPort(succeeded = 99),
            resilienceProperties,
            metrics(registry),
        )

        service.index(emptyList())

        assertEquals(0.0, registry.counterValue(ActionLogMetrics.INDEXED))
        assertEquals(0.0, registry.counterValue(ActionLogMetrics.ABANDONED))
    }
}
