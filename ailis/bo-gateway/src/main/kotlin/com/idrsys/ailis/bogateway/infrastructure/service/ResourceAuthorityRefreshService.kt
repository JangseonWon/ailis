package com.idrsys.ailis.bogateway.infrastructure.service

import com.idrsys.ailis.bogateway.infrastructure.security.ResourceAuthorityStore
import io.github.oshai.kotlinlogging.KotlinLogging
import io.micrometer.core.instrument.Counter
import io.micrometer.core.instrument.Gauge
import io.micrometer.core.instrument.MeterRegistry
import kotlinx.coroutines.CancellationException
import org.springframework.stereotype.Service
import java.util.concurrent.atomic.AtomicLong

/**
 * 권한 규칙 로드/갱신의 단일 창구.
 *
 * 실패 정책이 시점에 따라 다르다는 점이 핵심이다:
 * - 기동 시(initialLoad): 실패를 그대로 던진다 → 호출측이 기동을 중단시킨다.
 *   권한정보 없는 게이트웨이가 배포되지 않게 하는 기존 fail-fast 유지.
 * - 런타임(refresh): 실패해도 절대 죽이지 않고 기존 규칙을 그대로 유지한다.
 *   일시 장애(base-service 다운 등)로 게이트웨이가 무권한/무규칙 상태가 되면 안 된다.
 *
 * 갱신 트리거(Kafka consumer)가 유일한 자동 경로이므로, 유실을 조용히 넘기지 않도록
 * 성공/실패 카운터·마지막 갱신 시각·규칙 개수를 지표로 노출한다(기존 prometheus 스크랩에 실림).
 */
@Service
class ResourceAuthorityRefreshService(
    private val resourceConfigService: ResourceConfigService,
    private val store: ResourceAuthorityStore,
    meterRegistry: MeterRegistry,
) {
    private val log = KotlinLogging.logger {}

    private val refreshSuccess: Counter = Counter.builder(REFRESH_METRIC)
        .tag("result", "success").register(meterRegistry)
    private val refreshFailure: Counter = Counter.builder(REFRESH_METRIC)
        .tag("result", "failure").register(meterRegistry)
    private val lastRefreshEpochSecond = AtomicLong(0)

    init {
        Gauge.builder("authz.rules.count", store) { it.size().toDouble() }
            .description("게이트웨이가 판정에 사용 중인 동적 권한 규칙 수")
            .register(meterRegistry)
        Gauge.builder("authz.rules.last.refresh.time", lastRefreshEpochSecond) { it.get().toDouble() }
            .description("마지막 권한 규칙 갱신 성공 시각(epoch seconds). 0이면 기동 후 갱신 없음")
            .register(meterRegistry)
    }

    /** 기동 시 1회 로드. 실패는 호출측(ApplicationRunner)에서 기동 중단으로 이어진다. */
    suspend fun initialLoad() {
        val resourceList = resourceConfigService.getResourceAuthorityList(RESOURCE_TYPE)
        store.replaceAll(resourceList)
        markSuccess()
        log.info { "권한 규칙 최초 로드 완료 - ${resourceList.size}건" }
    }

    /** 런타임 갱신. 조회 성공 시에만 원자적으로 교체하고, 실패 시 기존 규칙 유지. */
    suspend fun refresh() {
        try {
            val resourceList = resourceConfigService.getResourceAuthorityList(RESOURCE_TYPE)
            store.replaceAll(resourceList)
            markSuccess()
            log.info { "권한 규칙 갱신 완료 - ${resourceList.size}건" }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            refreshFailure.increment()
            log.warn(e) { "권한 규칙 갱신 실패 - 기존 규칙 유지 (다음 이벤트 또는 재저장으로 재시도)" }
        }
    }

    private fun markSuccess() {
        refreshSuccess.increment()
        lastRefreshEpochSecond.set(System.currentTimeMillis() / 1000)
    }

    companion object {
        private const val RESOURCE_TYPE = "API"
        private const val REFRESH_METRIC = "authz.rules.refresh"
    }
}
