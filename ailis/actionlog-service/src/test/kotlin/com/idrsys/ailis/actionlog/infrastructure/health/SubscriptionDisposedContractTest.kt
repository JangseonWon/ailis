package com.idrsys.ailis.actionlog.infrastructure.health

import org.junit.jupiter.api.Test
import reactor.core.publisher.Flux
import java.io.IOException
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * HealthIndicator가 기대는 Reactor 계약을 고정한다.
 *
 * 컨슈머 생사 판정은 `subscription.isDisposed`에 전적으로 의존한다. 파이프라인이 오류로 끝났는데도
 * isDisposed가 false로 남는다면, health는 계속 UP을 보고하고 지금과 달라지는 게 없다.
 * 즉 이 계약이 깨지면 HealthIndicator 자체가 무의미해지므로 직접 확인한다.
 */
class SubscriptionDisposedContractTest {

    /** 운영 코드와 같은 형태로 구독한다(값 소비자 + 오류 소비자). */
    private fun <T> subscribeLikeProduction(source: Flux<T>) =
        source.subscribe({ }, { })

    @Test
    fun `오류로 끝난 구독은 isDisposed가 true다`() {
        val subscription = subscribeLikeProduction(Flux.error<Int>(IOException("파이프라인 중단")))

        assertTrue(subscription.isDisposed, "오류 종료를 감지하지 못하면 health가 계속 UP으로 남는다")
    }

    @Test
    fun `정상 완료된 구독도 isDisposed가 true다`() {
        val subscription = subscribeLikeProduction(Flux.just(1, 2, 3))

        assertTrue(subscription.isDisposed)
    }

    @Test
    fun `진행 중인 구독은 isDisposed가 false다`() {
        // 끝나지 않는 소스 = 정상 동작 중인 컨슈머
        val subscription = subscribeLikeProduction(Flux.never<Int>())

        assertFalse(subscription.isDisposed)

        subscription.dispose()
        assertTrue(subscription.isDisposed, "종료 시에는 정리된 것으로 보여야 한다")
    }
}
