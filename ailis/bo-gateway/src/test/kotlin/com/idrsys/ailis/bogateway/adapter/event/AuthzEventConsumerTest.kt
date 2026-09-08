package com.idrsys.ailis.bogateway.adapter.event

import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.idrsys.ailis.bogateway.infrastructure.service.ResourceAuthorityRefreshService
import com.idrsys.event.reactive.kafka.consumer.ConsumerTemplate
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.mockito.Mockito.mock
import org.springframework.beans.factory.ObjectProvider

/**
 * 공용 토픽(ailis-*.event)에는 타 도메인 이벤트가 함께 흐른다.
 * routingKey 필터가 정확한지, 그리고 불량 메시지가 예외 없이 스킵되는지 고정한다
 * (불량 메시지에 던지면 컨슈머 Flow 가 죽는다 — 이 갱신 경로는 유일한 자동 트리거다).
 */
class AuthzEventConsumerTest {

    private val consumer = AuthzEventConsumer(
        consumerTemplateProvider = emptyProvider(),
        refreshService = mock(ResourceAuthorityRefreshService::class.java),
        objectMapper = jacksonObjectMapper(),
    )

    private fun domainEventJson(routingKey: String) = """
        {
          "entityType": "ResourceChangedEvent",
          "routingKey": "$routingKey",
          "bodyPkey": "1",
          "body": "{\"resourceId\":1,\"action\":\"UPDATED\"}",
          "version": "1.0",
          "timestamp": 1756700000,
          "dataType": "JSON"
        }
    """.trimIndent()

    @Test
    fun `resource_changed 이벤트만 갱신을 트리거한다`() {
        assertTrue(consumer.shouldTriggerRefresh(domainEventJson("resource.changed")))
    }

    @Test
    fun `타 도메인 이벤트는 무시한다`() {
        assertFalse(consumer.shouldTriggerRefresh(domainEventJson("login.admin.succeeded")))
        assertFalse(consumer.shouldTriggerRefresh(domainEventJson("active-log.api-called")))
    }

    @Test
    fun `불량 메시지는 예외 없이 스킵된다`() {
        assertFalse(consumer.shouldTriggerRefresh("not-a-json"))
        assertFalse(consumer.shouldTriggerRefresh("""{"foo":"bar"}"""))
        assertFalse(consumer.shouldTriggerRefresh(null))
        assertFalse(consumer.shouldTriggerRefresh(""))
    }

    private fun emptyProvider(): ObjectProvider<ConsumerTemplate> = object : ObjectProvider<ConsumerTemplate> {
        override fun getObject(): ConsumerTemplate = throw IllegalStateException("빈 없음")
        override fun getIfAvailable(): ConsumerTemplate? = null
    }
}
