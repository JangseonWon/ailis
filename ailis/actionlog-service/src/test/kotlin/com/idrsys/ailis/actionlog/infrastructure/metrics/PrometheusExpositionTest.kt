package com.idrsys.ailis.actionlog.infrastructure.metrics

import io.micrometer.prometheusmetrics.PrometheusConfig
import io.micrometer.prometheusmetrics.PrometheusMeterRegistry
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Prometheus 노출 형식을 확인한다.
 *
 * 알람 규칙(`increase(actionlog_abandoned_total[5m]) > 0` 등)이 **지표 이름 문자열에 의존**하므로,
 * 이름이 예상과 다르면 규칙이 조용히 아무것도 매칭하지 않는다. 장애가 나도 알람이 안 오는데
 * 규칙 자체는 문법 오류가 없어 아무도 눈치채지 못한다.
 *
 * Micrometer는 `actionlog.indexed`를 Prometheus 규약에 맞게 바꿔서 내보내는데,
 * 그 변환 결과를 추측하지 않고 실제로 확인한다.
 */
class PrometheusExpositionTest {

    private fun scrapeAfterRecording(): String {
        val registry = PrometheusMeterRegistry(PrometheusConfig.DEFAULT)
        val metrics = ActionLogMetrics(registry)

        // 카운터는 값이 기록되기 전에는 노출되지 않을 수 있으므로 한 번씩 올린다.
        metrics.recordIndexed(3)
        metrics.recordAlreadyExists(1)
        metrics.recordAbandoned(2)
        metrics.recordParseFailure()
        metrics.recordTimestampSkew()

        return registry.scrape()
    }

    @Test
    fun `알람 규칙이 참조할 지표 이름이 실제로 노출된다`() {
        val scraped = scrapeAfterRecording()

        // 점이 밑줄로 바뀌고 _total 접미사가 붙는다는 전제를 실제 출력으로 확인한다.
        listOf(
            "actionlog_indexed_total",
            "actionlog_already_exists_total",
            "actionlog_abandoned_total",
            "actionlog_parse_failure_total",
            "actionlog_timestamp_skew_total",
        ).forEach { name ->
            assertTrue(scraped.contains(name), "지표 이름이 노출되지 않음: $name\n실제 출력:\n$scraped")
        }
    }

    @Test
    fun `기록한 값이 그대로 노출된다`() {
        val scraped = scrapeAfterRecording()

        // 유실 지표는 알람의 핵심이라 값까지 확인한다.
        assertTrue(
            scraped.lineSequence().any { it.startsWith("actionlog_abandoned_total") && it.endsWith("2.0") },
            "유실 건수가 값으로 노출되지 않음\n실제 출력:\n$scraped",
        )
    }

    @Test
    fun `설명이 함께 노출되어 대시보드에서 의미를 알 수 있다`() {
        val scraped = scrapeAfterRecording()

        assertTrue(
            scraped.contains("# HELP actionlog_abandoned_total"),
            "HELP 주석이 없으면 Grafana에서 지표의 의미를 알 수 없다\n실제 출력:\n$scraped",
        )
    }
}
