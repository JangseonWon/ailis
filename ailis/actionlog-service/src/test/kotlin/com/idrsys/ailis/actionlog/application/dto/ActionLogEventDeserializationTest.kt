package com.idrsys.ailis.actionlog.application.dto

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.event.vo.DomainEvent
import org.junit.jupiter.api.Test
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * bo-gateway가 발행한 이벤트가 이 서비스에서 그대로 역직렬화되는지 고정한다.
 *
 * 이 서비스에는 jackson-module-kotlin이 없어서(data-coll과 동일한 구성) Kotlin의 기본값이 적용되지 않고,
 * JSON에 없는 필드에는 null이 그대로 들어간다. 즉 ActionLogEvent에 non-null 필드를 추가하면
 * 컴파일은 통과하지만 런타임에 깨진다. 이벤트 계약이 레포 경계를 넘어 컴파일러가 잡아줄 수 없으므로 테스트로 남긴다.
 */
class ActionLogEventDeserializationTest {

    // 이 테스트가 기대는 건 두 가지뿐이라 빌더 기본값으로 충분하다.
    // (1) parameter-names/jsr310 모듈 등록 (2) 모르는 필드 무시.
    // 참고로 이 빌더가 Boot의 ObjectMapper와 완전히 같지는 않다. 날짜를 숫자로 쓸지 여부 등은 Boot가 따로 조정한다.
    private val objectMapper: ObjectMapper = Jackson2ObjectMapperBuilder.json().build()

    @Test
    fun `bo-gateway가 발행한 액션로그 이벤트를 역직렬화한다`() {
        val body = """{"pageUrl":"/bo/orders","requestUrl":"/api/base/orders","apiMethod":"GET","reqParam":"{page=[0]}","accessIpAddr":"10.0.0.1","timestamp":"2026-07-31T10:15:30.123456","reqUser":"admin01"}"""

        val domainEvent = objectMapper.readValue(domainEventPayload(body), DomainEvent::class.java)
        assertEquals("active-log.api-called", domainEvent.routingKey)

        val event = objectMapper.readValue(domainEvent.body, ActionLogEvent::class.java)

        assertEquals("/bo/orders", event.pageUrl)
        assertEquals("/api/base/orders", event.requestUrl)
        assertEquals("GET", event.apiMethod)
        assertEquals("{page=[0]}", event.reqParam)
        assertEquals("10.0.0.1", event.accessIpAddr)
        assertEquals("admin01", event.reqUser)
        assertEquals(LocalDateTime.parse("2026-07-31T10:15:30.123456"), event.timestamp)
        // bo-gateway의 ActionLogDto에는 아직 traceId 필드가 없다(OTel Phase 2 전까지 항상 null).
        assertNull(event.traceId)
    }

    @Test
    fun `reqParam과 accessIpAddr이 null인 이벤트도 역직렬화한다`() {
        // 쿼리 파라미터가 없는 GET 요청은 bo-gateway가 reqParam을 null로 실어 보낸다.
        val body = """{"pageUrl":"/bo/orders","requestUrl":"/api/base/orders","apiMethod":"GET","reqParam":null,"accessIpAddr":null,"timestamp":"2026-07-31T10:15:30.123456","reqUser":"UNKNOWN"}"""

        val domainEvent = objectMapper.readValue(domainEventPayload(body), DomainEvent::class.java)
        val event = objectMapper.readValue(domainEvent.body, ActionLogEvent::class.java)

        assertNull(event.reqParam)
        assertNull(event.accessIpAddr)
        // 미인증 요청은 ActionLogWebFilter가 reqUser를 "UNKNOWN"으로 채워서 보낸다.
        assertEquals("UNKNOWN", event.reqUser)
    }

    /**
     * ReactiveEventProducer.pubEvent()가 만들어내는 DomainEvent 형태.
     * body는 ActionLogDto를 직렬화한 "문자열"이라 JSON 안에 이스케이프된 채로 들어간다.
     */
    private fun domainEventPayload(body: String): String = """
        {
          "entityType": "ActionLogDto",
          "routingKey": "active-log.api-called",
          "bodyPkey": null,
          "body": ${objectMapper.writeValueAsString(body)},
          "version": "1.0",
          "timestamp": 1785467730,
          "dataType": "JSON"
        }
    """.trimIndent()
}
