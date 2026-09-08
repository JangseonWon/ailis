package com.idrsys.ailis.actionlog.infrastructure.config

import org.junit.jupiter.api.Test
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.test.context.runner.ApplicationContextRunner
import org.springframework.context.annotation.Configuration
import java.time.Duration
import kotlin.test.assertEquals

/**
 * app-config의 yml 키가 실제로 바인딩되는지 확인한다.
 *
 * @ConfigurationProperties는 키 이름이 틀려도 오류 없이 기본값을 쓴다. 그래서 오타가 나면
 * "설정했는데 안 먹는" 상태가 조용히 만들어지고, 장애가 나기 전까지 아무도 모른다.
 *
 * 아래 값은 전부 기본값과 다르게 잡아서, 바인딩이 안 되면 반드시 실패하도록 했다.
 * 키 목록은 app-config의 actionlog-service.yml과 같아야 한다(설정 파일이 별도 레포라 직접 읽을 수 없다).
 */
class ResiliencePropertiesBindingTest {

    @Configuration
    @EnableConfigurationProperties(AppConfig.ResilienceProperties::class)
    class TestConfig

    private val contextRunner = ApplicationContextRunner()
        .withUserConfiguration(TestConfig::class.java)
        .withPropertyValues(
            "actionlog.resilience.max-attempts=7",
            "actionlog.resilience.initial-backoff=123ms",
            "actionlog.resilience.backoff-multiplier=3.5",
            "actionlog.resilience.failure-rate-threshold=77",
            "actionlog.resilience.sliding-window-size=21",
            "actionlog.resilience.minimum-number-of-calls=9",
            "actionlog.resilience.wait-duration-in-open-state=42s",
            "actionlog.resilience.permitted-calls-in-half-open-state=4",
            "actionlog.resilience.max-batch-retry-backoff=99s",
            "actionlog.resilience.document-retry-backoff=3s",
        )

    @Test
    fun `yml에 쓴 키가 모두 바인딩된다`() {
        contextRunner.run { context ->
            val properties = context.getBean(AppConfig.ResilienceProperties::class.java)

            assertEquals(7, properties.maxAttempts)
            assertEquals(Duration.ofMillis(123), properties.initialBackoff)
            assertEquals(3.5, properties.backoffMultiplier)
            assertEquals(77f, properties.failureRateThreshold)
            assertEquals(21, properties.slidingWindowSize)
            assertEquals(9, properties.minimumNumberOfCalls)
            assertEquals(Duration.ofSeconds(42), properties.waitDurationInOpenState)
            assertEquals(4, properties.permittedCallsInHalfOpenState)
            assertEquals(Duration.ofSeconds(99), properties.maxBatchRetryBackoff)
            assertEquals(Duration.ofSeconds(3), properties.documentRetryBackoff)
        }
    }
}
