package com.idrsys.ailis.actionlog.adapter.external

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.actionlog.application.dto.ActionLogEvent
import com.idrsys.ailis.actionlog.application.dto.EnrichedActionLog
import com.idrsys.ailis.actionlog.infrastructure.config.AppConfig
import com.idrsys.ailis.actionlog.infrastructure.resilience.TestResilience
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.springframework.boot.autoconfigure.web.reactive.function.client.WebClientSsl
import org.springframework.boot.ssl.SslBundle
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder
import org.springframework.mock.http.client.reactive.MockClientHttpRequest
import org.springframework.web.reactive.function.client.ClientRequest
import org.springframework.web.reactive.function.client.ClientResponse
import org.springframework.web.reactive.function.client.ExchangeFunction
import org.springframework.web.reactive.function.client.ExchangeStrategies
import org.springframework.web.reactive.function.client.WebClient
import reactor.core.publisher.Mono
import java.net.URI
import java.time.LocalDateTime
import java.util.function.Consumer
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * WebClient를 실제로 태워서 ES로 나가는 요청을 그대로 확인한다.
 *
 * NDJSON 본문을 String으로 보내는 게 인코더에 받아들여지는지, 헤더/경로가 맞는지는
 * 순수 함수 테스트로는 확인되지 않고 실제 색인에서야 드러나기 때문에 여기서 검증한다.
 */
class ElasticsearchClientRequestTest {

    private object NoOpWebClientSsl : WebClientSsl {
        override fun fromBundle(bundleName: String): Consumer<WebClient.Builder> = Consumer { }
        override fun fromBundle(bundle: SslBundle): Consumer<WebClient.Builder> = Consumer { }
    }

    private val objectMapper: ObjectMapper = Jackson2ObjectMapperBuilder.json().build()

    /** 요청을 가로채 기록하고, 미리 정해둔 응답을 돌려준다. */
    private class CapturingExchange(private val responseJson: String) : ExchangeFunction {
        lateinit var request: ClientRequest
            private set

        override fun exchange(request: ClientRequest): Mono<ClientResponse> {
            this.request = request
            return Mono.just(
                ClientResponse.create(HttpStatus.OK)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .body(responseJson)
                    .build()
            )
        }

        /** ClientRequest의 본문은 BodyInserter라, 실제로 써봐야 바이트를 확인할 수 있다. */
        fun bodyAsString(): String {
            val mockRequest = MockClientHttpRequest(HttpMethod.POST, URI.create("/"))
            request.writeTo(mockRequest, ExchangeStrategies.withDefaults()).block()
            return mockRequest.bodyAsString.block() ?: ""
        }
    }

    private fun client(exchange: ExchangeFunction) = ElasticsearchClient(
        webClientBuilder = WebClient.builder().exchangeFunction(exchange),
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

    private fun enriched(offset: Long) = EnrichedActionLog(
        partition = 0,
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

    private fun successResponse(vararg ids: String): String {
        val items = ids.joinToString(",") { """{"create":{"_id":"$it","status":201}}""" }
        return """{"took":5,"errors":false,"items":[$items]}"""
    }

    @Test
    fun `alias 경로로 NDJSON 본문과 Basic 인증을 실어 보낸다`() = runTest {
        val exchange = CapturingExchange(successResponse("0-1", "0-2"))

        val result = client(exchange).bulkIndex(listOf(enriched(1), enriched(2)))

        assertEquals(2, result.succeeded)

        // 실제 인덱스명이 아니라 write alias로 보내야 rollover가 일어나도 앱 변경이 필요 없다.
        assertEquals("https://es.example:9200/action-log-write/_bulk", exchange.request.url().toString())
        assertEquals(MediaType.APPLICATION_NDJSON, exchange.request.headers().contentType)
        assertNotNull(exchange.request.headers().getFirst(HttpHeaders.AUTHORIZATION))
        assertTrue(exchange.request.headers().getFirst(HttpHeaders.AUTHORIZATION)!!.startsWith("Basic "))

        // 본문이 실제로 직렬화되는지(인코더가 x-ndjson을 받아주는지) 확인한다.
        val body = exchange.bodyAsString()
        assertTrue(body.endsWith("\n"))
        assertEquals(4, body.trimEnd('\n').split("\n").size)
        assertTrue(body.contains(""""create":{"_id":"0-1"}"""))
        assertTrue(body.contains(""""creator":"admin01""""))
    }

    @Test
    fun `응답 개수가 보낸 문서 수와 다르면 성공으로 처리하지 않는다`() = runTest {
        // 개수가 어긋난 응답을 성공으로 넘기면 호출부가 ack해서 색인 안 된 로그가 유실된다.
        val exchange = CapturingExchange(successResponse("0-1"))

        assertFailsWith<IllegalStateException> {
            client(exchange).bulkIndex(listOf(enriched(1), enriched(2)))
        }
    }

    @Test
    fun `색인할 게 없으면 ES를 호출하지 않는다`() = runTest {
        // 빈 본문으로 _bulk를 부르면 ES가 400을 돌려준다.
        val exchange = CapturingExchange(successResponse())

        val result = client(exchange).bulkIndex(emptyList())

        assertEquals(0, result.succeeded)
        assertFailsWith<UninitializedPropertyAccessException> { exchange.request }
    }
}
