package com.idrsys.ailis.actionlog.infrastructure.resilience

import io.github.resilience4j.circuitbreaker.CircuitBreaker
import io.github.resilience4j.kotlin.circuitbreaker.executeSuspendFunction
import io.github.resilience4j.kotlin.retry.executeSuspendFunction
import io.github.resilience4j.retry.Retry

/**
 * 외부 호출 하나를 재시도와 서킷브레이커로 감싼다.
 *
 * 재시도가 바깥, 서킷브레이커가 안쪽이다. 이렇게 해야 재시도할 때마다 서킷 상태를 확인하게 되고,
 * 서킷이 열린 뒤에는 남은 재시도 횟수를 낭비하지 않고 즉시 실패한다
 * (재시도 설정에서 CallNotPermittedException을 재시도 대상에서 제외해 둔다).
 */
class ResilientExecutor(
    private val retry: Retry,
    private val circuitBreaker: CircuitBreaker,
) {
    suspend fun <T> execute(block: suspend () -> T): T =
        retry.executeSuspendFunction {
            circuitBreaker.executeSuspendFunction(block)
        }
}
