package com.idrsys.ailis.actionlog.infrastructure.metrics

import io.micrometer.core.instrument.simple.SimpleMeterRegistry

/**
 * 테스트에서 쓰는 메트릭 헬퍼.
 *
 * SimpleMeterRegistry는 인메모리라 별도 정리가 필요 없고, 카운터 값을 그대로 읽을 수 있어
 * "지표가 실제로 올라갔는가"를 검증할 수 있다.
 */
internal fun metrics(registry: SimpleMeterRegistry = SimpleMeterRegistry()) = ActionLogMetrics(registry)

/** 카운터 누적값. 아직 한 번도 기록되지 않았으면 0.0. */
internal fun SimpleMeterRegistry.counterValue(name: String): Double =
    find(name).counter()?.count() ?: 0.0
