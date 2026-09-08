package com.idrsys.ailis.actionlog.infrastructure.resilience

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry
import io.github.resilience4j.retry.RetryConfig
import io.github.resilience4j.retry.RetryRegistry

/**
 * 테스트에서 쓰는 재시도/서킷브레이커 대역.
 * 재시도를 1회(= 재시도 없음)로 두어, 다른 동작을 검증하는 테스트가 백오프 때문에 느려지지 않게 한다.
 */
object TestResilience {
    fun factory(): ResilientExecutorFactory = ResilientExecutorFactory(
        circuitBreakerRegistry = CircuitBreakerRegistry.ofDefaults(),
        retryRegistry = RetryRegistry.of(RetryConfig.custom<Any>().maxAttempts(1).build()),
    )
}
