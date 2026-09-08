package com.idrsys.ailis.actionlog.infrastructure.resilience

import io.github.resilience4j.circuitbreaker.CallNotPermittedException
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry
import io.github.resilience4j.core.IntervalFunction
import io.github.resilience4j.retry.RetryConfig
import io.github.resilience4j.retry.RetryRegistry
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.io.IOException
import java.time.Duration
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ResilientExecutorTest {

    private fun factory(maxAttempts: Int, windowSize: Int = 100): ResilientExecutorFactory {
        val circuitBreakerConfig = CircuitBreakerConfig.custom()
            .slidingWindowType(CircuitBreakerConfig.SlidingWindowType.COUNT_BASED)
            .slidingWindowSize(windowSize)
            .minimumNumberOfCalls(windowSize)
            .failureRateThreshold(50f)
            .waitDurationInOpenState(Duration.ofSeconds(10))
            .build()

        val retryConfig = RetryConfig.custom<Any>()
            .maxAttempts(maxAttempts)
            // 테스트가 백오프 때문에 느려지지 않도록 간격을 최소로 둔다.
            .intervalFunction(IntervalFunction.of(Duration.ofMillis(1)))
            .ignoreExceptions(CallNotPermittedException::class.java)
            .build()

        return ResilientExecutorFactory(
            circuitBreakerRegistry = CircuitBreakerRegistry.of(circuitBreakerConfig),
            retryRegistry = RetryRegistry.of(retryConfig),
        )
    }

    @Test
    fun `일시적으로 실패해도 상한 안에서 다시 시도해 성공시킨다`() = runTest {
        var attempts = 0

        val result = factory(maxAttempts = 3).create("test").execute {
            attempts++
            if (attempts < 3) throw IOException("일시적 오류")
            "성공"
        }

        assertEquals("성공", result)
        assertEquals(3, attempts)
    }

    @Test
    fun `상한을 넘겨도 실패하면 예외를 그대로 올린다`() = runTest {
        var attempts = 0

        assertFailsWith<IOException> {
            factory(maxAttempts = 3).create("test").execute {
                attempts++
                throw IOException("계속 실패")
            }
        }

        assertEquals(3, attempts)
    }

    @Test
    fun `실패가 쌓이면 서킷이 열려 호출 자체를 하지 않는다`() = runTest {
        // 응답하지 못하는 대상에 계속 요청을 보내는 자원 낭비를 막는 것이 서킷브레이커의 목적이다.
        val executor = factory(maxAttempts = 1, windowSize = 2).create("test")
        var attempts = 0

        repeat(2) {
            assertFailsWith<IOException> {
                executor.execute {
                    attempts++
                    throw IOException("장애")
                }
            }
        }
        assertEquals(2, attempts)

        assertFailsWith<CallNotPermittedException> {
            executor.execute {
                attempts++
                "여기까지 오면 안 된다"
            }
        }
        assertEquals(2, attempts, "서킷이 열린 뒤에는 실제 호출이 일어나지 않아야 한다")
    }
}
