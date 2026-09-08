package com.idrsys.ailis.actionlog.infrastructure.metrics

import io.micrometer.core.instrument.Counter
import io.micrometer.core.instrument.MeterRegistry
import org.springframework.stereotype.Component

/**
 * 액션로그 파이프라인의 상태를 알람 규칙으로 쓸 수 있는 형태로 노출한다.
 *
 * 지금까지 이 정보들은 로그 문자열 마커로만 남아서, 유실이 나도 사람이 로그를 열어보기 전에는 알 수 없었다.
 * 카운터로 올려두면 Prometheus/Alertmanager가 규칙으로 잡아 Teams로 알릴 수 있다.
 *
 * 비즈니스 코드가 MeterRegistry를 직접 알지 않도록 여기서 한 겹 감싼다.
 * 테스트에서는 SimpleMeterRegistry를 넣어 값 증가를 그대로 검증할 수 있다.
 *
 * **카운터는 단조 증가값이라 그 자체로는 의미가 적다.** 알람은 보통 증가율로 건다.
 * 예) `increase(actionlog_abandoned_total[5m]) > 0`, `rate(actionlog_indexed_total[10m]) == 0`
 */
@Component
class ActionLogMetrics(registry: MeterRegistry) {

    /** ES에 새로 색인된 문서 수. 이 값이 늘지 않으면 적재가 멈춘 것이다. */
    private val indexed: Counter = Counter.builder(INDEXED)
        .description("ES에 새로 색인된 액션로그 문서 수")
        .register(registry)

    /**
     * 이미 존재해서(409) 건너뛴 문서 수.
     *
     * 재전달로 같은 문서를 다시 보낸 정상 상황이라 실패가 아니다. 다만 이 값이 색인 수보다 크게 높으면
     * 배치가 반복 재전달되고 있다는 뜻이라, ack가 안 되고 있는지 의심할 단서가 된다.
     */
    private val alreadyExists: Counter = Counter.builder(ALREADY_EXISTS)
        .description("이미 존재해 건너뛴 액션로그 문서 수(409)")
        .register(registry)

    /**
     * 재시도 상한을 넘겨 버린 문서 수. **실제 유실이며 가장 중요한 지표다.**
     * 0보다 커지는 순간 알람이 떠야 한다.
     */
    private val abandoned: Counter = Counter.builder(ABANDONED)
        .description("재시도 상한 초과로 색인을 포기한 액션로그 문서 수(유실)")
        .register(registry)

    /** 역직렬화에 실패해 건너뛴 메시지 수. 간헐적이면 무시해도 되나 급증하면 스키마 변경을 의심한다. */
    private val parseFailure: Counter = Counter.builder(PARSE_FAILURE)
        .description("역직렬화 실패로 건너뛴 액션로그 메시지 수")
        .register(registry)

    /**
     * 이벤트 시각을 KST로 해석한 값이 Kafka 발행 시각과 크게 어긋난 건수.
     *
     * 발행자(bo-gateway)의 타임존 전제가 깨졌을 때 드러나라고 둔 감시 장치다.
     * 평소 0이어야 하며, 늘기 시작하면 색인된 시각이 통째로 어긋나고 있다는 뜻이다.
     */
    private val timestampSkew: Counter = Counter.builder(TIMESTAMP_SKEW)
        .description("이벤트 시각과 Kafka 발행 시각이 크게 어긋난 건수")
        .register(registry)

    fun recordIndexed(count: Int) = indexed.increment(count.toDouble())

    fun recordAlreadyExists(count: Int) = alreadyExists.increment(count.toDouble())

    fun recordAbandoned(count: Int) = abandoned.increment(count.toDouble())

    fun recordParseFailure() = parseFailure.increment()

    fun recordTimestampSkew() = timestampSkew.increment()

    companion object {
        // Prometheus에서는 점이 밑줄로 바뀌어 actionlog_indexed_total 형태가 된다.
        const val INDEXED = "actionlog.indexed"
        const val ALREADY_EXISTS = "actionlog.already.exists"
        const val ABANDONED = "actionlog.abandoned"
        const val PARSE_FAILURE = "actionlog.parse.failure"
        const val TIMESTAMP_SKEW = "actionlog.timestamp.skew"
    }
}
