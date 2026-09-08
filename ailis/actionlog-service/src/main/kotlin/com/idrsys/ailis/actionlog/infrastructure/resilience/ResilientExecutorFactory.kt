package com.idrsys.ailis.actionlog.infrastructure.resilience

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry
import io.github.resilience4j.retry.RetryRegistry
import org.springframework.stereotype.Component

/**
 * 호출 대상별로 독립된 재시도/서킷브레이커 인스턴스를 만들어 준다.
 * 이름을 나눠야 ES 장애가 base-service 호출까지 막지 않는다.
 */
@Component
class ResilientExecutorFactory(
    private val circuitBreakerRegistry: CircuitBreakerRegistry,
    private val retryRegistry: RetryRegistry,
) {
    fun create(name: String): ResilientExecutor =
        ResilientExecutor(
            retry = retryRegistry.retry(name),
            circuitBreaker = circuitBreakerRegistry.circuitBreaker(name),
        )
}
