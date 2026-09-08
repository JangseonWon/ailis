package com.idrsys.ailis.actionlog.application.service

import com.idrsys.ailis.actionlog.application.dto.ActionLogEvent
import com.idrsys.ailis.actionlog.application.dto.ActionLogRecord
import com.idrsys.ailis.actionlog.application.dto.BulkIndexResult
import com.idrsys.ailis.actionlog.application.dto.DeptSummary
import com.idrsys.ailis.actionlog.application.dto.EnrichedActionLog
import com.idrsys.ailis.actionlog.application.dto.UserSummary
import com.idrsys.ailis.actionlog.application.required.external.ActionLogIndexPort
import com.idrsys.ailis.actionlog.application.required.external.UserPort
import com.idrsys.ailis.actionlog.infrastructure.config.AppConfig
import com.idrsys.ailis.actionlog.infrastructure.metrics.metrics
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class ActionLogIndexServiceTest {

    private class FakeUserPort(private val users: List<UserSummary>) : UserPort {
        val requestedIds = mutableListOf<Collection<String>>()

        override suspend fun findUsersByIds(userIds: Collection<String>): List<UserSummary> {
            requestedIds += userIds
            return users.filter { it.userId in userIds }
        }
    }

    /**
     * @param failedIdsPerAttempt N번째 호출에서 실패로 응답할 문서 ID 목록. 목록을 벗어난 호출은 전부 성공한다.
     */
    private class FakeIndexPort(private val failedIdsPerAttempt: List<Set<String>> = emptyList()) : ActionLogIndexPort {
        val calls = mutableListOf<List<EnrichedActionLog>>()
        val indexed: List<EnrichedActionLog> get() = calls.flatten()

        override suspend fun bulkIndex(actionLogs: List<EnrichedActionLog>): BulkIndexResult {
            calls += actionLogs
            val failedIds = failedIdsPerAttempt.getOrElse(calls.size - 1) { emptySet() }
            val failures = actionLogs
                .filter { it.documentId in failedIds }
                .map { BulkIndexResult.Failure(it.documentId, 503, "unavailable") }
            return BulkIndexResult(actionLogs.size - failures.size, 0, failures)
        }
    }

    private val resilienceProperties = AppConfig.ResilienceProperties()

    private fun service(userPort: UserPort, indexPort: ActionLogIndexPort = FakeIndexPort()) =
        ActionLogIndexService(userPort, indexPort, resilienceProperties, metrics())

    private fun record(offset: Long, reqUser: String) = ActionLogRecord(
        partition = 0,
        offset = offset,
        event = ActionLogEvent(
            pageUrl = "/bo/orders",
            requestUrl = "/api/base/orders",
            apiMethod = "GET",
            timestamp = LocalDateTime.parse("2026-07-31T10:15:30"),
            reqUser = reqUser,
        ),
    )

    @Test
    fun `같은 사용자가 여러 번 등장해도 조회는 중복 없이 한 번만 요청한다`() = runTest {
        val userPort = FakeUserPort(listOf(UserSummary(userId = "admin01", userNm = "홍길동")))

        service(userPort).index(listOf(record(1, "admin01"), record(2, "admin01"), record(3, "admin02")))

        assertEquals(1, userPort.requestedIds.size)

        val requested = userPort.requestedIds.single()
        // toSet()으로 비교하면 중복이 지워져서 중복 제거 여부를 검증하지 못한다. 건수부터 확인한다.
        assertEquals(2, requested.size)
        assertEquals(setOf("admin01", "admin02"), requested.toSet())
    }

    @Test
    fun `액션로그가 없으면 base-service도 ES도 호출하지 않는다`() = runTest {
        val userPort = FakeUserPort(emptyList())
        val indexPort = FakeIndexPort()

        service(userPort, indexPort).index(emptyList())

        assertTrue(userPort.requestedIds.isEmpty())
        assertTrue(indexPort.indexed.isEmpty())
    }

    @Test
    fun `enrich된 결과가 그대로 색인으로 넘어간다`() = runTest {
        val userPort = FakeUserPort(listOf(UserSummary(userId = "admin01", userNm = "홍길동")))
        val indexPort = FakeIndexPort()

        service(userPort, indexPort).index(listOf(record(1, "admin01"), record(2, "admin02")))

        assertEquals(2, indexPort.indexed.size)
        assertEquals(listOf("0-1", "0-2"), indexPort.indexed.map { it.documentId })
        assertEquals("홍길동", indexPort.indexed.first().userNm)
    }

    @Test
    fun `일부 문서만 실패하면 실패한 문서만 다시 보낸다`() = runTest {
        // 이미 성공한 문서까지 재전송하면 배치 크기만큼 부하가 반복된다.
        val indexPort = FakeIndexPort(failedIdsPerAttempt = listOf(setOf("0-2")))

        service(FakeUserPort(emptyList()), indexPort)
            .index(listOf(record(1, "admin01"), record(2, "admin01"), record(3, "admin01")))

        assertEquals(2, indexPort.calls.size)
        assertEquals(listOf("0-1", "0-2", "0-3"), indexPort.calls[0].map { it.documentId })
        assertEquals(listOf("0-2"), indexPort.calls[1].map { it.documentId })
    }

    @Test
    fun `계속 실패하는 문서는 상한까지만 재시도하고 포기한다`() = runTest {
        // 붙들고 무한 재시도하면 해당 파티션이 그 문서에서 영구히 막힌다(poison message).
        // 예외를 던져도 호출부가 배치를 재전달받아 같은 문제를 반복하므로, 포기하고 넘어가야 한다.
        val indexPort = FakeIndexPort(failedIdsPerAttempt = List(10) { setOf("0-1") })

        service(FakeUserPort(emptyList()), indexPort).index(listOf(record(1, "admin01")))

        assertEquals(3, indexPort.calls.size)
    }

    @Test
    fun `문서 재시도 사이에는 간격을 둔다`() = runTest {
        // ES 색인 큐 포화처럼 잠시 뒤면 풀리는 실패가 많다. 몰아치면 같은 이유로 또 거절당해
        // 조금만 기다렸으면 들어갔을 문서까지 상한을 소진하고 버려진다.
        val indexPort = FakeIndexPort(failedIdsPerAttempt = List(10) { setOf("0-1") })
        val startedAt = currentTime

        service(FakeUserPort(emptyList()), indexPort).index(listOf(record(1, "admin01")))

        val expected = resilienceProperties.documentRetryBackoff.toMillis() * 3
        assertEquals(expected, currentTime - startedAt, "재시도 횟수만큼 대기해야 한다")
    }

    @Test
    fun `enrich 결과에 사용자와 부서가 채워진다`() = runTest {
        val userPort = FakeUserPort(
            listOf(
                UserSummary(
                    userId = "admin01",
                    userNm = "홍길동",
                    deptCd = "D001",
                    dept = DeptSummary(deptNm = "개발팀"),
                )
            )
        )
        val enriched = service(userPort).enrich(listOf(record(1, "admin01")))

        assertEquals("홍길동", enriched.single().userNm)
        assertEquals("D001", enriched.single().deptCd)
        assertEquals("개발팀", enriched.single().deptNm)
    }

    @Test
    fun `cco_user에 없는 사용자는 이름이 UNKNOWN이고 부서는 비어있다`() = runTest {
        // 퇴사자이거나, 미인증 요청이라 bo-gateway가 reqUser를 "UNKNOWN"으로 실어보낸 경우.
        val enriched = service(FakeUserPort(emptyList()))
            .enrich(listOf(record(1, "UNKNOWN"), record(2, "retired99")))

        // all{}은 빈 리스트에서도 true라서, 건수를 먼저 못박아야 헛통과하지 않는다.
        assertEquals(2, enriched.size)
        assertTrue(enriched.all { it.userNm == "UNKNOWN" })
        assertTrue(enriched.all { it.deptCd == null })
        assertTrue(enriched.all { it.deptNm == null })
    }
}
