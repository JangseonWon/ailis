package com.idrsys.ailis.actionlog.adapter.kafka

import io.github.resilience4j.circuitbreaker.CallNotPermittedException
import io.github.resilience4j.circuitbreaker.CircuitBreaker
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import org.springframework.web.reactive.function.client.WebClientRequestException
import org.springframework.web.reactive.function.client.WebClientResponseException
import java.io.IOException
import java.net.ConnectException
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import java.net.URI
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 배치를 보류하고 기다릴지, 파이프라인을 끊어 드러낼지 가르는 판단을 고정한다.
 *
 * 잘못 분류하면 두 방향 모두 나쁘다. 설정 오류를 재시도로 분류하면 색인이 멈춘 채 경고만 쌓이고,
 * 일시적 장애를 영구 오류로 분류하면 ES 재시작 한 번에 컨슈머가 죽는다.
 */
class RetryableOutageTest {

    private fun responseException(status: HttpStatus) = WebClientResponseException.create(
        status.value(),
        status.reasonPhrase,
        HttpHeaders.EMPTY,
        ByteArray(0),
        null,
    )

    @Test
    fun `서버 장애와 접속 실패는 기다리면 회복될 수 있으므로 재시도한다`() {
        assertTrue(ActionLogEventSubscriber.isRetryableOutage(responseException(HttpStatus.SERVICE_UNAVAILABLE)))
        assertTrue(ActionLogEventSubscriber.isRetryableOutage(responseException(HttpStatus.INTERNAL_SERVER_ERROR)))
        assertTrue(ActionLogEventSubscriber.isRetryableOutage(responseException(HttpStatus.BAD_GATEWAY)))
        assertTrue(ActionLogEventSubscriber.isRetryableOutage(IOException("connection reset")))
        assertTrue(
            ActionLogEventSubscriber.isRetryableOutage(
                WebClientRequestException(ConnectException("refused"), HttpMethod.POST, URI.create("/"), HttpHeaders.EMPTY)
            )
        )
    }

    @Test
    fun `요청 과다는 잠시 뒤 풀리므로 재시도한다`() {
        assertTrue(ActionLogEventSubscriber.isRetryableOutage(responseException(HttpStatus.TOO_MANY_REQUESTS)))
    }

    @Test
    fun `서킷이 열려 거절된 호출은 재시도 대상이다`() {
        val circuitBreaker = CircuitBreaker.ofDefaults("test")
        assertTrue(ActionLogEventSubscriber.isRetryableOutage(CallNotPermittedException.createCallNotPermittedException(circuitBreaker)))
    }

    @Test
    fun `인증 권한 오류는 사람이 고치기 전엔 회복되지 않으므로 재시도하지 않는다`() {
        // 비밀번호가 틀렸거나 alias 권한이 없는 경우. 영원히 재시도하면 멈춰 있다는 사실이 묻힌다.
        assertFalse(ActionLogEventSubscriber.isRetryableOutage(responseException(HttpStatus.UNAUTHORIZED)))
        assertFalse(ActionLogEventSubscriber.isRetryableOutage(responseException(HttpStatus.FORBIDDEN)))
        assertFalse(ActionLogEventSubscriber.isRetryableOutage(responseException(HttpStatus.BAD_REQUEST)))
    }

    @Test
    fun `코드 버그는 기다려도 달라지지 않으므로 재시도하지 않는다`() {
        assertFalse(ActionLogEventSubscriber.isRetryableOutage(NullPointerException()))
        assertFalse(ActionLogEventSubscriber.isRetryableOutage(IllegalStateException("응답 개수 불일치")))
    }
}
