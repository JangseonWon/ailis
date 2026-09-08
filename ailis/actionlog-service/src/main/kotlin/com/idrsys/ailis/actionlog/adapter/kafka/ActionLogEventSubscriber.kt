package com.idrsys.ailis.actionlog.adapter.kafka

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.actionlog.application.dto.ActionLogEvent
import com.idrsys.ailis.actionlog.application.dto.ActionLogRecord
import com.idrsys.ailis.actionlog.application.service.ActionLogIndexService
import com.idrsys.ailis.actionlog.domain.enums.RoutingKey
import com.idrsys.ailis.actionlog.infrastructure.config.AppConfig
import com.idrsys.ailis.actionlog.infrastructure.metrics.ActionLogMetrics
import com.idrsys.event.vo.DomainEvent
import io.github.oshai.kotlinlogging.KotlinLogging
import io.github.resilience4j.circuitbreaker.CallNotPermittedException
import jakarta.annotation.PostConstruct
import jakarta.annotation.PreDestroy
import kotlinx.coroutines.reactor.mono
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClientException
import org.springframework.web.reactive.function.client.WebClientResponseException
import reactor.core.Disposable
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import reactor.kafka.receiver.KafkaReceiver
import reactor.kafka.receiver.ReceiverRecord
import reactor.util.retry.Retry
import java.io.IOException
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime

@Component
class ActionLogEventSubscriber(
    private val kafkaReceiver: KafkaReceiver<String, String>,
    private val objectMapper: ObjectMapper,
    private val batchProperties: AppConfig.ConsumerBatchProperties,
    private val resilienceProperties: AppConfig.ResilienceProperties,
    private val actionLogService: ActionLogIndexService,
    private val metrics: ActionLogMetrics,
) {
    private val log = KotlinLogging.logger {}

    private var subscription: Disposable? = null

    /**
     * 컨슈머 파이프라인이 살아있는지.
     *
     * 파이프라인이 끝나면(설정 오류로 중단, 예상 못 한 예외 등) 프로세스는 멀쩡히 떠 있는데 아무것도
     * 소비하지 않는 상태가 된다. actuator 기본 health는 이걸 모르므로 별도로 노출한다.
     */
    val isRunning: Boolean
        get() = subscription?.isDisposed == false

    companion object {
        // 파싱 실패는 재시도해도 결과가 같은 영구 오류(스키마 불일치 등)라서 재시도 대상이 아니다.
        // 대신 모니터링에서 따로 식별/알람할 수 있도록 구분되는 마커를 남긴다.
        private const val PARSE_FAILURE_MARKER = "ACTIONLOG_PARSE_FAILURE"

        // concatMap의 기본 prefetch(32)를 쓰면 배치 32개(= max-size의 32배 레코드)를 미리 당겨온다.
        // 그러면 처리가 멈춰도 Kafka에서 계속 읽어들여 메모리에 쌓이므로, 최대 한 배치만 앞서 준비하도록 제한한다.
        private const val BATCH_PREFETCH = 1

        /**
         * 기다리면 회복될 수 있는 실패인지 판단한다.
         *
         * 인증 실패(401)나 권한 부족(403) 같은 설정 오류는 사람이 고치기 전에는 절대 복구되지 않는다.
         * 이런 걸 계속 재시도하면 경고 로그만 쌓인 채 색인이 멈춰 있다는 사실이 묻히므로, 재시도하지 않고 드러낸다.
         */
        // 타임존 전제가 깨진 것은 데이터가 조용히 9시간 밀리는 문제라, 모니터링에서 따로 잡을 수 있게 마커를 붙인다.
        private const val TIMESTAMP_SKEW_MARKER = "ACTIONLOG_TIMESTAMP_SKEW"

        /** 이 이상 벌어지면 타임존 해석이 틀렸다고 본다. 정상이면 밀리초 차이여야 한다. */
        private val MAX_TIMESTAMP_SKEW: Duration = Duration.ofHours(1)

        /**
         * 이벤트 시각을 KST로 해석한 값이 Kafka 레코드 시각과 크게 어긋나는지 본다.
         *
         * `now`와 비교하지 않는 이유: 장애 복구 중 밀린 메시지를 따라잡을 때도 이벤트가 정당하게 오래된 상태라
         * 오탐이 난다. 게다가 "타임존을 잘못 해석한 경우"와 "밀려서 늦게 처리된 경우"가 둘 다 과거 방향이라
         * 구분되지 않는다.
         *
         * Kafka 레코드 시각은 발행 시점에 producer가 찍는 epoch millis라 타임존과 무관하고,
         * bo-gateway는 DTO를 만들자마자 발행하므로 정상이라면 둘의 차이가 밀리초 수준이어야 한다.
         * 컨슈머가 얼마나 밀렸든 이 비교는 영향을 받지 않는다.
         */
        internal fun isTimestampSkewed(recordTimestampMillis: Long, eventTimestamp: LocalDateTime): Boolean {
            val recordTime = Instant.ofEpochMilli(recordTimestampMillis)
            val assumedTime = eventTimestamp.atZone(ActionLogEvent.EVENT_ZONE).toInstant()
            return Duration.between(recordTime, assumedTime).abs() > MAX_TIMESTAMP_SKEW
        }

        internal fun isRetryableOutage(error: Throwable): Boolean = when (error) {
            is CallNotPermittedException -> true
            is IOException -> true
            is WebClientResponseException ->
                error.statusCode.is5xxServerError || error.statusCode.value() == HttpStatus.TOO_MANY_REQUESTS.value()
            // 응답 자체를 받지 못한 경우(접속 불가 등)
            is WebClientException -> true
            else -> false
        }
    }

    @PostConstruct
    fun subscribe() {
        // concatMap이라 배치는 항상 한 번에 하나씩 순차 처리된다.
        // 앞 배치가 끝나기 전에는 다음 배치로 넘어가지 않으므로, 처리가 느려지면 Kafka 읽기도 함께 느려진다.
        subscription = kafkaReceiver.receive()
            .toBatches(batchProperties)
            .concatMap({ records -> mono { processBatch(records) }.retryOnOutage(records.size) }, BATCH_PREFETCH)
            .subscribe(
                { },
                { error ->
                    log.error(error) { "액션로그 Consumer 파이프라인이 중단되었습니다. 재기동 전까지 색인이 멈춥니다." }
                },
            )
    }

    @PreDestroy
    fun unsubscribe() {
        subscription?.dispose()
    }

    /**
     * ES나 base-service가 죽어 있는 동안 배치를 ack하지 않고 붙들어 둔다.
     *
     * concatMap이 다음 배치로 넘어가지 않으므로 Kafka에서 새로 읽어오는 것도 함께 멈춘다.
     * 그동안 이벤트는 토픽에 쌓이고, 복구되면 이어서 처리된다(토픽 보존기간을 넘기지 않는 한 유실 없음).
     *
     * 인프라 장애로 볼 수 있는 예외만 재시도한다. 그 외(코드 버그 등)는 아무리 기다려도 달라지지 않으므로,
     * 조용히 반복하지 않고 파이프라인을 끊어 드러나게 한다.
     */
    private fun Mono<Unit>.retryOnOutage(batchSize: Int): Mono<Unit> = retryWhen(
        Retry.backoff(Long.MAX_VALUE, resilienceProperties.initialBackoff)
            .maxBackoff(resilienceProperties.maxBatchRetryBackoff)
            .filter(Companion::isRetryableOutage)
            .doBeforeRetry { signal ->
                log.warn(signal.failure()) {
                    "외부 연동 실패로 배치 ${batchSize}건을 보류합니다. ack하지 않으므로 유실은 없습니다. " +
                        "(누적 ${signal.totalRetries() + 1}회)"
                }
            }
    )

    private suspend fun processBatch(records: List<ReceiverRecord<String, String>>) {
        val actionLogs = records.mapNotNull(::toActionLogRecord)

        // 여기서 예외가 나면 아래 ack에 도달하지 못해 배치가 재전달된다.
        // 실패한 배치만 건너뛰고 다음 배치를 ack하면 파티션 offset이 넘어가 유실되므로, 중간에 삼키지 않는다.
        actionLogService.index(actionLogs)

        // 배치는 최대 max-wait 간격으로 계속 만들어지므로 info로 남기면 로그가 과하다.
        log.debug { "배치 처리 완료: 전체 ${records.size}건, 액션로그 ${actionLogs.size}건" }

        // ack는 배치 처리가 끝난 뒤에만 수행한다.
        // reactor-kafka는 파티션별로 ack된 최대 offset을 커밋하므로, 건너뛴 메시지까지 포함해
        // 배치 전체를 ack해야 파티션이 다음으로 진행된다.
        records.forEach { it.receiverOffset().acknowledge() }
    }

    private fun toActionLogRecord(record: ReceiverRecord<String, String>): ActionLogRecord? {
        val event = parse(record, record.value(), DomainEvent::class.java, "DomainEvent") ?: return null

        if (event.routingKey != RoutingKey.ACTIVE_LOG_API_CALLED.code) {
            // 같은 토픽으로 로그인 이력, 배치잡 트리거 이벤트도 함께 들어오므로 정상 상황이다.
            log.debug { "액션로그 외 이벤트 건너뜀: routingKey=${event.routingKey}" }
            return null
        }

        val actionLog = parse(record, event.body, ActionLogEvent::class.java, "ActionLogEvent") ?: return null

        if (isTimestampSkewed(record.timestamp(), actionLog.timestamp)) {
            metrics.recordTimestampSkew()
            log.warn {
                "$TIMESTAMP_SKEW_MARKER 이벤트 시각을 KST로 해석한 값이 Kafka 발행 시각과 크게 다릅니다. " +
                    "발행자(bo-gateway)의 타임존 전제가 깨졌을 수 있습니다. " +
                    "kafka=${Instant.ofEpochMilli(record.timestamp())}, " +
                    "event(KST해석)=${actionLog.timestamp.atZone(ActionLogEvent.EVENT_ZONE).toInstant()}, " +
                    "${position(record)}"
            }
        }

        return ActionLogRecord(partition = record.partition(), offset = record.offset(), event = actionLog)
    }

    /**
     * 역직렬화 실패와 "결과가 null"인 경우를 함께 걸러낸다.
     *
     * Jackson은 본문이 JSON 리터럴 `null`이면 예외를 던지지 않고 null을 돌려준다. Kafka 삭제 표식(tombstone)이라
     * value 자체가 null인 경우도 있다. 확인하지 않으면 호출부에서 NPE가 나는데, 그 NPE는 재시도 대상이 아니라
     * 파이프라인을 끊는다. ack 전이라 재기동해도 같은 메시지에서 또 죽어 크래시 루프가 된다.
     */
    private fun <T : Any> parse(
        record: ReceiverRecord<String, String>,
        json: String?,
        type: Class<T>,
        label: String,
    ): T? {
        val parsed = runCatching { json?.let { objectMapper.readValue(it, type) } }
            .getOrElse { error ->
                metrics.recordParseFailure()
                log.error(error) { "$PARSE_FAILURE_MARKER $label 역직렬화 실패: ${position(record)}, raw=$json" }
                return null
            }

        if (parsed == null) {
            metrics.recordParseFailure()
            log.error { "$PARSE_FAILURE_MARKER $label 이 null이다: ${position(record)}, raw=$json" }
        }
        return parsed
    }

    private fun position(record: ReceiverRecord<String, String>) =
        "${record.topic()}-${record.partition()}@${record.offset()}"
}

/**
 * 레코드를 건수(max-size) 또는 시간(max-wait) 단위로 묶는다.
 *
 * 세 번째 인자(fairBackpressure)를 반드시 켜야 한다. 끄면 타이머가 발화한 시점에 다운스트림 수요가 0일 때
 * 버퍼를 흘려보내지 못하고 파이프라인 전체를 OverflowException으로 끝낸다.
 * 배치 처리가 버퍼 주기보다 오래 걸리면 발생하는데, 이 서비스는 장애 시 배치를 붙들고 기다리는 게
 * 핵심 설계라 그 상황이 정상 동작에 속한다. 즉 장애가 날 때마다 컨슈머가 죽는다.
 *
 * fair 구현은 수요가 없으면 내부 큐(배치 크기의 4배)에 담고 Kafka 요청을 멈춘다. 우리가 원하는 backpressure다.
 */
internal fun <T> Flux<T>.toBatches(properties: AppConfig.ConsumerBatchProperties): Flux<List<T>> =
    bufferTimeout(properties.maxSize, properties.maxWait, true)
