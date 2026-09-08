package com.idrsys.ailis.actionlog.infrastructure.config

import io.github.resilience4j.circuitbreaker.CallNotPermittedException
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry
import io.github.resilience4j.core.IntervalFunction
import io.github.resilience4j.micrometer.tagged.TaggedCircuitBreakerMetrics
import io.github.resilience4j.micrometer.tagged.TaggedRetryMetrics
import io.github.resilience4j.retry.RetryConfig
import io.github.resilience4j.retry.RetryRegistry
import io.github.oshai.kotlinlogging.KotlinLogging
import io.micrometer.core.instrument.MeterRegistry
import org.springframework.beans.factory.InitializingBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class ResilienceConfig {
    private val log = KotlinLogging.logger {}

    @Bean
    fun circuitBreakerRegistry(properties: AppConfig.ResilienceProperties): CircuitBreakerRegistry {
        val config = CircuitBreakerConfig.custom()
            .failureRateThreshold(properties.failureRateThreshold)
            .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
            .slidingWindowSize(properties.slidingWindowSize)
            .minimumNumberOfCalls(properties.minimumNumberOfCalls)
            .waitDurationInOpenState(properties.waitDurationInOpenState)
            .permittedNumberOfCallsInHalfOpenState(properties.permittedCallsInHalfOpenState)
            .build()

        return CircuitBreakerRegistry.of(config).apply {
            eventPublisher.onEntryAdded { event ->
                val circuitBreaker = event.addedEntry

                // 서킷이 열리고 닫히는 건 운영 중 원인 파악의 출발점이라 반드시 남긴다.
                circuitBreaker.eventPublisher.onStateTransition { transition ->
                    log.warn { "서킷브레이커 상태 변경: ${transition.circuitBreakerName} ${transition.stateTransition}" }
                }

                // 서킷이 실패로 기록한 "진짜 원인"을 남긴다.
                // 이게 없으면, 예컨대 접속 불가로 서킷이 열린 뒤 원인이 401로 바뀌었을 때
                // half-open 탐색 호출의 401이 재시도 안에서 소진되고 밖으로는 CallNotPermittedException만 나온다.
                // 그러면 로그에는 "보류 중"과 상태 전이만 반복되고 진짜 원인은 한 줄도 안 남는다.
                circuitBreaker.eventPublisher.onError { errorEvent ->
                    log.warn(errorEvent.throwable) {
                        "외부 호출 실패로 기록됨: ${errorEvent.circuitBreakerName}"
                    }
                }
            }
        }
    }

    @Bean
    fun retryRegistry(properties: AppConfig.ResilienceProperties): RetryRegistry {
        val config = RetryConfig.custom<Any>()
            .maxAttempts(properties.maxAttempts)
            .intervalFunction(
                IntervalFunction.ofExponentialBackoff(properties.initialBackoff, properties.backoffMultiplier)
            )
            // 서킷이 열려 거절된 호출은 다시 시도해도 같은 결과다. 남은 재시도 횟수만 소모하므로 제외한다.
            .ignoreExceptions(CallNotPermittedException::class.java)
            .build()

        return RetryRegistry.of(config)
    }

    /**
     * 서킷브레이커·재시도 상태를 /actuator/prometheus 로 내보낸다.
     *
     * 이 서비스는 resilience4j-spring-boot3 스타터가 아니라 개별 모듈을 직접 쓰기 때문에
     * 자동 바인딩이 없다. MeterRegistry만 추가해서는 지표가 하나도 나오지 않아 여기서 직접 붙인다.
     *
     * 이걸로 아래가 노출된다. 서킷 상태는 로그를 뒤지지 않고도 알람으로 잡을 수 있는 값이다.
     *   resilience4j_circuitbreaker_state{name="elasticsearch",state="open"}
     *   resilience4j_circuitbreaker_calls_seconds_count{kind="failed"}
     *   resilience4j_retry_calls_total{kind="successful_with_retry"}
     */
    @Bean
    fun resilience4jMetricsBinder(
        meterRegistry: MeterRegistry,
        circuitBreakerRegistry: CircuitBreakerRegistry,
        retryRegistry: RetryRegistry,
    ) = InitializingBean {
        TaggedCircuitBreakerMetrics.ofCircuitBreakerRegistry(circuitBreakerRegistry).bindTo(meterRegistry)
        TaggedRetryMetrics.ofRetryRegistry(retryRegistry).bindTo(meterRegistry)
    }
}
