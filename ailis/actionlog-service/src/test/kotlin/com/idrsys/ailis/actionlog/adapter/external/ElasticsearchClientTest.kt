package com.idrsys.ailis.actionlog.adapter.external

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.actionlog.application.dto.ActionLogEvent
import com.idrsys.ailis.actionlog.application.dto.EnrichedActionLog
import com.idrsys.ailis.actionlog.infrastructure.config.AppConfig
import com.idrsys.ailis.actionlog.infrastructure.resilience.TestResilience
import org.junit.jupiter.api.Test
import org.springframework.boot.autoconfigure.web.reactive.function.client.WebClientSsl
import org.springframework.boot.ssl.SslBundle
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder
import org.springframework.web.reactive.function.client.WebClient
import java.time.LocalDateTime
import java.util.function.Consumer
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ElasticsearchClientTest {

    // 생성자에서 WebClient만 조립하고 통신은 하지 않으므로, SSL 번들은 아무 것도 안 하는 대역으로 충분하다.
    private object NoOpWebClientSsl : WebClientSsl {
        override fun fromBundle(bundleName: String): Consumer<WebClient.Builder> = Consumer { }
        override fun fromBundle(bundle: SslBundle): Consumer<WebClient.Builder> = Consumer { }
    }

    private val objectMapper: ObjectMapper = Jackson2ObjectMapperBuilder.json().build()

    private val client = ElasticsearchClient(
        webClientBuilder = WebClient.builder(),
        webClientSsl = NoOpWebClientSsl,
        executorFactory = TestResilience.factory(),
        properties = AppConfig.ElasticsearchProperties(
            endpoint = "https://es.example:9200",
            username = "action-log-app",
            password = "secret",
            writeAlias = "action-log-write",
            searchIndex = "action-log-test-*",
        ),
        objectMapper = objectMapper,
    )

    private fun enriched(partition: Int, offset: Long) = EnrichedActionLog(
        partition = partition,
        offset = offset,
        event = ActionLogEvent(
            pageUrl = "/bo/orders",
            requestUrl = "/api/base/orders",
            apiMethod = "GET",
            timestamp = LocalDateTime.parse("2026-07-31T10:15:30"),
            reqUser = "admin01",
        ),
        userNm = "홍길동",
        deptCd = null,
        deptNm = null,
    )

    @Test
    fun `bulk 본문은 액션 줄과 문서 줄이 번갈아 나오고 매 줄이 개행으로 끝난다`() {
        val body = client.toNdjson(listOf(enriched(0, 1), enriched(3, 42)))

        assertTrue(body.endsWith("\n"), "마지막 줄도 개행으로 끝나야 ES가 받아들인다")

        val lines = body.trimEnd('\n').split("\n")
        assertEquals(4, lines.size)

        // append-only 계정이라 index가 아니라 create만 쓸 수 있다.
        assertEquals("""{"create":{"_id":"0-1"}}""", lines[0])
        assertEquals("""{"create":{"_id":"3-42"}}""", lines[2])
        assertTrue(lines[1].contains("\"creator\":\"admin01\""))
    }

    @Test
    fun `빈 목록이면 빈 본문을 만든다`() {
        assertEquals("", client.toNdjson(emptyList()))
    }

    @Test
    fun `409는 실패가 아니라 이미 존재하는 것으로 센다`() {
        val response = BulkResponse(
            errors = true,
            items = listOf(
                BulkResponse.Item(BulkResponse.Result(id = "0-1", status = 201)),
                BulkResponse.Item(BulkResponse.Result(id = "0-2", status = 409)),
                BulkResponse.Item(BulkResponse.Result(id = "0-3", status = 200)),
            ),
        )

        val result = client.classify(listOf(enriched(0, 1), enriched(0, 2), enriched(0, 3)), response)

        assertEquals(2, result.succeeded)
        assertEquals(1, result.alreadyExists)
        assertTrue(result.failures.isEmpty())
    }

    @Test
    fun `409 외의 오류는 실패로 모으고 사유를 남긴다`() {
        val response = BulkResponse(
            errors = true,
            items = listOf(
                BulkResponse.Item(BulkResponse.Result(id = "0-1", status = 201)),
                BulkResponse.Item(
                    BulkResponse.Result(
                        id = "0-2",
                        status = 400,
                        error = BulkResponse.Error(type = "mapper_parsing_exception", reason = "failed to parse field"),
                    )
                ),
            ),
        )

        val result = client.classify(listOf(enriched(0, 1), enriched(0, 2)), response)

        assertEquals(1, result.succeeded)
        assertEquals(0, result.alreadyExists)
        assertEquals(1, result.failures.size)
        assertEquals("0-2", result.failures.single().documentId)
        assertEquals(400, result.failures.single().status)
        assertEquals("failed to parse field", result.failures.single().reason)
    }

    @Test
    fun `create 결과가 빠진 항목도 어느 문서인지 알 수 있다`() {
        // 응답의 _id로 짝지으면 이 항목은 "어느 문서에도 해당 없는 실패"가 되어,
        // 재시도 대상에서 빠지고 포기 마커도 없이 ack되어 버린다.
        val response = BulkResponse(
            errors = true,
            items = listOf(
                BulkResponse.Item(BulkResponse.Result(id = "0-1", status = 201)),
                BulkResponse.Item(create = null),
            ),
        )

        val result = client.classify(listOf(enriched(0, 1), enriched(0, 2)), response)

        assertEquals(1, result.succeeded)
        assertEquals(1, result.failures.size)
        assertEquals("0-2", result.failures.single().documentId, "순서로 짝지어 문서를 특정해야 한다")
    }

    @Test
    fun `bulk 응답 파싱은 실제 ES 응답 형태를 따른다`() {
        val json = """
            {
              "took": 30,
              "errors": true,
              "items": [
                {"create": {"_index": "action-log-000001", "_id": "0-1", "status": 201, "result": "created"}},
                {"create": {"_index": "action-log-000001", "_id": "0-2", "status": 409,
                  "error": {"type": "version_conflict_engine_exception", "reason": "document already exists"}}}
              ]
            }
        """.trimIndent()

        val result = client.classify(
            listOf(enriched(0, 1), enriched(0, 2)),
            objectMapper.readValue(json, BulkResponse::class.java),
        )

        assertEquals(1, result.succeeded)
        assertEquals(1, result.alreadyExists)
        assertTrue(result.failures.isEmpty())
    }
}
