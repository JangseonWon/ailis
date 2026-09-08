package com.idrsys.ailis.exgateway.application.service

import com.idrsys.ailis.exgateway.application.dto.inner.LimsResampleUpsertCommand
import com.idrsys.ailis.exgateway.application.dto.request.LimsResampleCommand
import com.idrsys.ailis.exgateway.application.required.external.ReqServicePort
import com.idrsys.ailis.exgateway.infrastructure.config.LimsProperties
import com.idrsys.ailis.exgateway.support.unsupported
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * LimsResampleService: LIMS 요청을 req-service inner 호출로 옮기는 얇은 프록시가 맞는지 확인한다.
 *
 * ReqServicePort 가짜는 upsertTstResample 만 구현한다. 그 외 메서드(예: getTstItemStatus)가 호출되면
 * UnsupportedOperationException 으로 즉시 실패하므로 "상태 게이트를 적용하지 않는다"는 설계도 함께 검증된다.
 */
class LimsResampleServiceTest {

    private class PortFake : ReqServicePort by unsupported<ReqServicePort>() {
        data class Call(val tstReqDt: LocalDate, val tstReqNo: Long, val tstCd: String, val command: LimsResampleUpsertCommand)
        val calls = mutableListOf<Call>()

        override suspend fun upsertTstResample(
            tstReqDt: LocalDate,
            tstReqNo: Long,
            tstCd: String,
            command: LimsResampleUpsertCommand
        ) {
            calls += Call(tstReqDt, tstReqNo, tstCd, command)
        }
    }

    private fun props(bypass: Boolean) = LimsProperties().apply { bypassMode = bypass }

    private val command = LimsResampleCommand(
        resampleCd = "RSMP_DF",
        resampleReqDtime = LocalDateTime.of(2026, 9, 3, 10, 0),
        memo = "검체 용혈"
    )

    @Test
    fun `접수번호를 일자와 번호로 분해해 그대로 req-service에 넘긴다`() = runTest {
        val port = PortFake()

        LimsResampleService(port, props(bypass = false))
            .requestResample("202609031715068", "N006", command, "LIMS-01")

        assertEquals(1, port.calls.size)
        val call = port.calls.single()
        assertEquals(LocalDate.of(2026, 9, 3), call.tstReqDt)
        assertEquals(1715068L, call.tstReqNo)
        assertEquals("N006", call.tstCd)
        assertEquals("RSMP_DF", call.command.resampleCd)
        assertEquals(LocalDateTime.of(2026, 9, 3, 10, 0), call.command.resampleReqDtime)
        assertEquals("검체 용혈", call.command.memo)
        assertEquals("LIMS-01", call.command.updater)
    }

    @Test
    fun `memo가 없으면 null 그대로 넘긴다 - 정규화는 req-service 책임`() = runTest {
        val port = PortFake()

        LimsResampleService(port, props(bypass = false))
            .requestResample("202609031715068", "N006", command.copy(memo = null), "LIMS")

        assertEquals(null, port.calls.single().command.memo)
    }

    @Test
    fun `updater가 비어 있으면 LIMS로 채운다`() = runTest {
        val port = PortFake()

        LimsResampleService(port, props(bypass = false))
            .requestResample("202609031715068", "N006", command, "")

        assertEquals("LIMS", port.calls.single().command.updater)
    }

    @Test
    fun `요청일시가 없으면 null 그대로 넘겨 req-service가 수신 시각을 쓰게 한다`() = runTest {
        val port = PortFake()

        LimsResampleService(port, props(bypass = false))
            .requestResample("202609031715068", "N006", command.copy(resampleReqDtime = null), "LIMS")

        assertEquals(null, port.calls.single().command.resampleReqDtime)
    }

    @Test
    fun `bypassMode면 req-service를 호출하지 않는다`() = runTest {
        val port = PortFake()

        LimsResampleService(port, props(bypass = true))
            .requestResample("202609031715068", "N006", command, "LIMS")

        assertTrue(port.calls.isEmpty())
    }

    @Test
    fun `접수번호 형식이 틀리면 400 예외이고 req-service를 호출하지 않는다`() = runTest {
        val port = PortFake()
        val service = LimsResampleService(port, props(bypass = false))

        assertFailsWith<IllegalArgumentException> { service.requestResample("2026-09-03", "N006", command, "LIMS") }
        assertFailsWith<IllegalArgumentException> { service.requestResample("abc", "N006", command, "LIMS") }
        assertTrue(port.calls.isEmpty())
    }
}
