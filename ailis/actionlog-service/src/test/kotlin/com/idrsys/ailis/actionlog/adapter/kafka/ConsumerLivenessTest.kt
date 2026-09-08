package com.idrsys.ailis.actionlog.adapter.kafka

import com.idrsys.ailis.actionlog.application.dto.ActionLogRecord
import com.idrsys.ailis.actionlog.application.required.external.ActionLogIndexPort
import com.idrsys.ailis.actionlog.application.dto.BulkIndexResult
import com.idrsys.ailis.actionlog.application.dto.EnrichedActionLog
import com.idrsys.ailis.actionlog.application.dto.UserSummary
import com.idrsys.ailis.actionlog.application.required.external.UserPort
import com.idrsys.ailis.actionlog.application.service.ActionLogIndexService
import com.idrsys.ailis.actionlog.infrastructure.config.AppConfig
import com.idrsys.ailis.actionlog.infrastructure.health.ActionLogConsumerHealthIndicator
import com.idrsys.ailis.actionlog.infrastructure.metrics.metrics
import org.apache.kafka.clients.consumer.Consumer
import org.apache.kafka.clients.consumer.ConsumerRecord
import org.junit.jupiter.api.Test
import org.springframework.boot.actuate.health.Status
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import reactor.kafka.receiver.KafkaReceiver
import reactor.kafka.receiver.ReceiverRecord
import reactor.kafka.sender.TransactionManager
import java.io.IOException
import java.util.function.Function
import kotlin.test.assertEquals

/**
 * 컨슈머 파이프라인이 끝났을 때 health가 DOWN으로 바뀌는지 확인한다.
 *
 * 파이프라인이 죽어도 프로세스는 살아있어서 기본 health는 UP으로 남는다. 그러면 "설정 오류는 재시도하지
 * 말고 드러낸다"는 원칙에 따라 일부러 끊어놓고도 끊긴 걸 아무도 모르게 된다.
 * 실제 Subscriber를 띄워서, 소스가 끝났을 때 판정이 실제로 뒤집히는지 본다.
 */
class ConsumerLivenessTest {

    /** receive()만 의미 있는 최소 대역. 나머지는 이 테스트에서 호출되지 않는다. */
    private class FakeKafkaReceiver(
        private val source: Flux<ReceiverRecord<String, String>>,
    ) : KafkaReceiver<String, String> {
        override fun receive(prefetch: Int?): Flux<ReceiverRecord<String, String>> = source
        override fun receiveBatch(prefetch: Int?): Flux<Flux<ReceiverRecord<String, String>>> = Flux.empty()
        override fun receiveAutoAck(prefetch: Int?): Flux<Flux<ConsumerRecord<String, String>>> = Flux.empty()
        override fun receiveAtmostOnce(prefetch: Int?): Flux<ConsumerRecord<String, String>> = Flux.empty()
        override fun receiveExactlyOnce(
            transactionManager: TransactionManager?,
            prefetch: Int?,
        ): Flux<Flux<ConsumerRecord<String, String>>> = Flux.empty()
        override fun <T : Any?> doOnConsumer(function: Function<Consumer<String, String>, out T>?): Mono<T> = Mono.empty()
    }

    private object EmptyUserPort : UserPort {
        override suspend fun findUsersByIds(userIds: Collection<String>): List<UserSummary> = emptyList()
    }

    private object NoOpIndexPort : ActionLogIndexPort {
        override suspend fun bulkIndex(actionLogs: List<EnrichedActionLog>) = BulkIndexResult(0, 0, emptyList())
    }

    private fun subscriberOn(source: Flux<ReceiverRecord<String, String>>): ActionLogEventSubscriber {
        val resilience = AppConfig.ResilienceProperties()
        return ActionLogEventSubscriber(
            kafkaReceiver = FakeKafkaReceiver(source),
            objectMapper = Jackson2ObjectMapperBuilder.json().build(),
            batchProperties = AppConfig.ConsumerBatchProperties(),
            resilienceProperties = resilience,
            actionLogService = ActionLogIndexService(EmptyUserPort, NoOpIndexPort, resilience, metrics()),
            metrics = metrics(),
        )
    }

    private fun healthOf(subscriber: ActionLogEventSubscriber): Status =
        ActionLogConsumerHealthIndicator(subscriber).health().status

    @Test
    fun `구독이 살아있으면 health는 UP이다`() {
        val subscriber = subscriberOn(Flux.never())
        subscriber.subscribe()

        assertEquals(Status.UP, healthOf(subscriber))

        subscriber.unsubscribe()
    }

    @Test
    fun `파이프라인이 오류로 끝나면 health가 DOWN이 된다`() {
        // 설정 오류(401 등)처럼 재시도하지 않고 끊는 경우를 흉내낸다.
        val subscriber = subscriberOn(Flux.error(IOException("파이프라인 중단")))
        subscriber.subscribe()

        assertEquals(Status.DOWN, healthOf(subscriber), "끊긴 걸 health가 알려주지 못하면 아무도 모른다")
    }

    @Test
    fun `구독 전에는 health가 DOWN이다`() {
        // 기동 실패로 subscribe에 도달하지 못한 경우.
        assertEquals(Status.DOWN, healthOf(subscriberOn(Flux.never())))
    }
}
