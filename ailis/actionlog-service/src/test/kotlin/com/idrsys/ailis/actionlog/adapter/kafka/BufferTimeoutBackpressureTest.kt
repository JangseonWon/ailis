package com.idrsys.ailis.actionlog.adapter.kafka

import com.idrsys.ailis.actionlog.infrastructure.config.AppConfig
import kotlinx.coroutines.reactor.mono
import org.junit.jupiter.api.Test
import reactor.core.Exceptions
import reactor.core.publisher.Flux
import reactor.test.StepVerifier
import java.time.Duration
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * 배치 처리가 버퍼 주기보다 오래 걸릴 때 파이프라인이 살아남는지 고정한다.
 *
 * 이 서비스는 장애 시 배치를 ack하지 않고 붙들어 기다리는 게 핵심 설계라, "처리가 오래 걸리는 상황"이
 * 예외가 아니라 정상 동작에 속한다. 그런데 그때 파이프라인이 죽으면 복구 설계 자체가 성립하지 않는다.
 *
 * 이 실패는 파이프라인을 실제로 흘려봐야만 드러난다. 개별 함수 테스트로는 절대 잡히지 않는 축이다.
 */
class BufferTimeoutBackpressureTest {

    private val batchProperties = AppConfig.ConsumerBatchProperties(
        maxSize = 100,
        maxWait = Duration.ofMillis(100),
    )

    /** 처리가 버퍼 주기보다 5배 느린, 실제 파이프라인과 같은 모양. */
    private fun Flux<List<Int>>.processSlowly(): Flux<Int> =
        concatMap({ batch -> mono { batch.size }.delayElement(Duration.ofMillis(500)) }, 1)

    private fun source() = Flux.interval(Duration.ofMillis(10)).map { it.toInt() }.take(60)

    @Test
    fun `처리가 버퍼 주기보다 오래 걸려도 파이프라인이 죽지 않는다`() {
        // 운영 코드가 실제로 쓰는 toBatches를 그대로 호출한다.
        val batches = source().toBatches(batchProperties)
            .processSlowly()
            .collectList()
            .block(Duration.ofSeconds(30))

        assertTrue(!batches.isNullOrEmpty(), "배치가 하나도 안 나오면 안 된다")
        assertEquals(60, batches.sum(), "유입된 60건이 빠짐없이 배치로 나와야 한다")
    }

    @Test
    fun `fairBackpressure를 끄면 같은 상황에서 오버플로로 끝난다`() {
        // toBatches가 세 번째 인자를 켜야 하는 이유를 고정해둔다.
        // 이 테스트가 깨지면 Reactor 동작이 바뀐 것이므로 fair 전환의 근거를 다시 확인해야 한다.
        //
        // 첫 배치의 처리가 끝나기도 전에 후속 타이머가 발화하며 죽기 때문에,
        // 다운스트림에는 원소가 하나도 도달하지 못한다.
        val unfair = source()
            .bufferTimeout(batchProperties.maxSize, batchProperties.maxWait)
            .processSlowly()

        StepVerifier.create(unfair)
            .expectErrorMatches { Exceptions.isOverflow(it) }
            .verify(Duration.ofSeconds(30))
    }
}
