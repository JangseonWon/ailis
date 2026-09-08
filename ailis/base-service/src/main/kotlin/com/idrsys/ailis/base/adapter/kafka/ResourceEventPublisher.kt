package com.idrsys.ailis.base.adapter.kafka

import com.idrsys.ailis.base.application.dto.event.ResourceChangedEvent
import com.idrsys.event.kafka.producer.ReactiveEventProducer
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.springframework.beans.factory.DisposableBean
import org.springframework.stereotype.Component

/**
 * 리소스 변경 이벤트 발행 — bo-gateway 가 이 이벤트로 권한 규칙을 재기동 없이 갱신한다.
 *
 * 호출 규약: 반드시 트랜잭션 커밋 후(컨트롤러에서 유스케이스 리턴 후)에 호출할 것.
 * @Transactional 서비스 메서드 안에서 발행하면 커밋 전에 이벤트가 나가서,
 * 게이트웨이가 즉시 재조회할 때 옛 데이터를 읽을 수 있다.
 *
 * 발행은 요청 응답과 분리한다(fire-and-forget 별도 스코프):
 * 브로커 장애 시 producer 가 max.block(기본 60초) 동안 블로킹될 수 있는데,
 * 그 대기가 리소스 저장 API 의 응답을 잡아두면 안 된다.
 * 발행 실패는 WARN 만 남긴다 — 저장 자체는 이미 성공했고, 게이트웨이 반영이 누락되면
 * 해당 리소스를 재저장하는 것으로 복구된다(이벤트 재발행).
 */
@Component
class ResourceEventPublisher : DisposableBean {
    private val log = KotlinLogging.logger {}
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO + CoroutineName("resource-event-publisher"))

    fun publishChanged(resourceId: Long?, action: String) {
        scope.launch {
            try {
                ReactiveEventProducer.coPubEvent(
                    ROUTING_KEY,
                    resourceId?.toString(),
                    ResourceChangedEvent(resourceId, action),
                )
                log.debug { "리소스 변경 이벤트 발행 - resourceId=$resourceId, action=$action" }
            } catch (e: Exception) {
                log.warn { "리소스 변경 이벤트 발행 실패(게이트웨이 권한 미갱신 — 재저장으로 복구 가능): ${e.message}" }
            }
        }
    }

    override fun destroy() {
        scope.cancel()
    }

    companion object {
        // bo-gateway AuthzEventConsumer.ROUTING_KEY 와 짝. 한쪽만 바꾸면 갱신이 조용히 끊긴다.
        const val ROUTING_KEY = "resource.changed"
        const val ACTION_CREATED = "CREATED"
        const val ACTION_UPDATED = "UPDATED"
        const val ACTION_DELETED = "DELETED"
    }
}
