package com.idrsys.ailis.bogateway.adapter.event

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.bogateway.infrastructure.service.ResourceAuthorityRefreshService
import com.idrsys.event.reactive.kafka.consumer.ConsumerTemplate
import com.idrsys.event.vo.DomainEvent
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.reactive.asFlow
import org.springframework.beans.factory.DisposableBean
import org.springframework.beans.factory.ObjectProvider
import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.ApplicationListener
import org.springframework.stereotype.Component

/**
 * 권한 변경 이벤트 수신부 — 재기동 없는 권한 갱신의 유일한 자동 트리거.
 *
 * base-service 가 리소스 저장(등록/수정/삭제) 커밋 후 공용 토픽에 routingKey
 * "resource.changed" 로 발행하면, 여기서 받아 DB 재조회를 트리거한다.
 * 이벤트 본문은 신뢰하지 않는다 — 항상 base-service 재조회로만 규칙을 만들므로
 * 위조/오염된 이벤트가 권한 변조로 이어질 수 없다(불필요한 재조회가 최악).
 *
 * 장애 정책:
 * - 이 루프는 유일한 자동 갱신 경로이므로 어떤 예외에도 죽으면 안 된다.
 *   지수 백오프(최대 5분)로 무한 재구독한다.
 * - 역직렬화 실패 메시지도 ack 후 스킵한다. 라이브러리의 receive<T>() 는 실패 시
 *   ack 없이 Flow 를 죽여서, 재구독하면 같은 독약 메시지를 무한 재생하게 된다 —
 *   그래서 kafkaReceiver 를 직접 사용한다.
 * - ConsumerTemplate 빈이 없으면(consumer 설정 누락) 기동은 막지 않되 WARN 을 남긴다.
 *   이 경우 갱신 트리거가 없으므로 권한 변경은 재기동 전까지 반영되지 않는다.
 *
 * 다중 파드: 파드마다 유니크한 consumer group(설정의 ${HOSTNAME})이라 전 파드가
 * 같은 이벤트를 각자 수신한다. auto-offset-reset=latest — 과거 이벤트는 재생하지 않는다
 * (기동 시 initialLoad 가 어차피 최신 상태로 시작시킨다).
 */
@Component
class AuthzEventConsumer(
    private val consumerTemplateProvider: ObjectProvider<ConsumerTemplate>,
    private val refreshService: ResourceAuthorityRefreshService,
    private val objectMapper: ObjectMapper,
) : ApplicationListener<ApplicationReadyEvent>, DisposableBean {

    private val log = KotlinLogging.logger {}
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default + CoroutineName("authz-event-consumer"))

    override fun onApplicationEvent(event: ApplicationReadyEvent) {
        val consumerTemplate = consumerTemplateProvider.ifAvailable
        if (consumerTemplate == null) {
            log.warn {
                "ConsumerTemplate 빈이 없어 권한 갱신 트리거가 비활성화됩니다. " +
                    "spring.kafka.consumer 설정(enabled/topics/group-id)을 확인하세요. " +
                    "이 상태에서는 권한 변경이 재기동 전까지 반영되지 않습니다."
            }
            return
        }
        scope.launch { consumeForever(consumerTemplate) }
    }

    private suspend fun consumeForever(consumerTemplate: ConsumerTemplate) {
        var backoffMillis = INITIAL_BACKOFF_MILLIS
        while (true) {
            try {
                consumerTemplate.kafkaReceiver.receive().asFlow().collect { record ->
                    backoffMillis = INITIAL_BACKOFF_MILLIS  // 정상 수신 중이면 백오프 리셋
                    try {
                        if (shouldTriggerRefresh(record.value())) {
                            log.info { "권한 변경 이벤트 수신 - offset=${record.offset()}, 규칙 갱신 시작" }
                            refreshService.refresh()  // 내부에서 실패를 삼킨다(기존 규칙 유지)
                        }
                    } finally {
                        // 처리 성패와 무관하게 ack — 독약 메시지로 오프셋이 멈추는 것을 막는다.
                        record.receiverOffset().acknowledge()
                    }
                }
                // receive() Flow 가 정상 완료되는 경우도 재구독 대상이다.
            } catch (e: CancellationException) {
                throw e  // 앱 종료(scope.cancel) — 재구독하지 않는다
            } catch (e: Exception) {
                log.warn(e) { "권한 이벤트 컨슈머 오류 - ${backoffMillis}ms 후 재구독" }
            }
            delay(backoffMillis)
            backoffMillis = (backoffMillis * 2).coerceAtMost(MAX_BACKOFF_MILLIS)
        }
    }

    /**
     * 이 메시지가 권한 갱신을 트리거해야 하는가.
     * 공용 토픽에는 타 도메인 이벤트(login.*, batch-job.* 등)도 흐르므로 routingKey 로 거른다.
     * 역직렬화 실패(비 DomainEvent 형식)는 false — 스킵.
     */
    internal fun shouldTriggerRefresh(rawMessage: String?): Boolean {
        if (rawMessage.isNullOrBlank()) return false
        return runCatching {
            objectMapper.readValue(rawMessage, DomainEvent::class.java).routingKey == ROUTING_KEY
        }.getOrElse {
            log.warn { "권한 이벤트 역직렬화 실패(스킵) - ${it.message}" }
            false
        }
    }

    override fun destroy() {
        scope.cancel()
    }

    companion object {
        const val ROUTING_KEY = "resource.changed"
        private const val INITIAL_BACKOFF_MILLIS = 1_000L
        private const val MAX_BACKOFF_MILLIS = 300_000L
    }
}
