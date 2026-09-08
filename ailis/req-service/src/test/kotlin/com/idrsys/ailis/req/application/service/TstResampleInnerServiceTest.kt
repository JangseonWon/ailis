package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.TstReportInfo
import com.idrsys.ailis.req.application.dto.query.TstResampleInfo
import com.idrsys.ailis.req.application.dto.request.tstReport.TstReportUpsertCommand
import com.idrsys.ailis.req.application.dto.request.tstResample.TstResampleUpsertCommand
import com.idrsys.ailis.req.application.dto.response.TstItemStatusResponse
import com.idrsys.ailis.req.application.dto.response.inner.BaseSysCodeResponse
import com.idrsys.ailis.req.application.required.external.BaseServicePort
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstReport.TstReportInnerRepository
import com.idrsys.ailis.req.application.required.repository.tstResample.TstResampleInnerRepository
import com.idrsys.ailis.req.support.unsupported
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * TstResampleInnerService 케이스별 검증.
 *
 * 저장소/외부 포트는 가짜 구현으로 대체하고, 서비스가 "무엇을 저장하고 무엇을 거부하는가"만 본다.
 * 특히 다음 세 가지가 이 서비스를 만든 이유라 각각 실패 케이스로 고정한다:
 * - 사유코드 조회 실패(500)와 사유코드 무효(400)를 구분한다
 * - 취소된 검사항목은 거부한다
 * - 결과 테이블 행은 없을 때만 만들고, 있으면 건드리지 않는다
 */
class TstResampleInnerServiceTest {

    private val tstReqDt = LocalDate.of(2026, 9, 3)
    private val tstReqNo = 1715068L
    private val tstCd = "N006"
    private val now = LocalDateTime.of(2026, 9, 3, 10, 0)
    private val command = TstResampleUpsertCommand(
        resampleCd = "RSMP_DF",
        resampleReqDtime = now,
        updater = "LIMS"
    )

    // ---------- fakes ----------

    private class ResampleRepoFake : TstResampleInnerRepository {
        var stored: TstResampleInfo? = null
        val upserts = mutableListOf<TstResampleUpsertCommand>()

        override suspend fun findByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String) = stored

        override suspend fun upsert(
            tstReqDt: LocalDate,
            tstReqNo: Long,
            tstCd: String,
            command: TstResampleUpsertCommand
        ): TstResampleInfo {
            upserts += command
            return TstResampleInfo(
                tstResampleId = "resample-id",
                tstReqDt = tstReqDt,
                tstReqNo = tstReqNo,
                tstCd = tstCd,
                resampleCd = command.resampleCd,
                memo = command.memo,
                resampleReqDtime = command.resampleReqDtime ?: LocalDateTime.now(),
                creator = command.updater,
                createDtime = LocalDateTime.now(),
                updater = command.updater,
                updateDtime = LocalDateTime.now()
            ).also { stored = it }
        }
    }

    private class ReportRepoFake(var existing: TstReportInfo?) :
        TstReportInnerRepository by unsupported<TstReportInnerRepository>() {
        val upserts = mutableListOf<TstReportUpsertCommand>()

        override suspend fun findByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String) = existing

        override suspend fun upsert(command: TstReportUpsertCommand): TstReportInfo {
            upserts += command
            return reportInfo(command.tstReqDt, command.tstReqNo, command.tstCd).also { existing = it }
        }
    }

    private fun itemRepo(status: TstItemStatusResponse?) =
        object : TstItemCustomRepository by unsupported<TstItemCustomRepository>() {
            override suspend fun findTstItemStatusByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String) = status
        }

    /** codes = 코드 → use_yn. null 이면 base-service 조회 실패를 흉내낸다 */
    private fun basePort(codes: Map<String, Boolean>?) =
        object : BaseServicePort by unsupported<BaseServicePort>() {
            override suspend fun getChildrenSystemCodes(cateCds: List<String>): Map<String, List<BaseSysCodeResponse>>? =
                codes?.let { m -> mapOf("RSMP" to m.map { (cd, useYn) -> sysCode(cd, useYn) }) }
        }

    private val activeCodes = mapOf("RSMP_DF" to true, "RSMP_GZ" to true)

    private fun service(
        resampleRepo: ResampleRepoFake = ResampleRepoFake(),
        itemStatus: TstItemStatusResponse? = TstItemStatusResponse(tstReqStatCd = "RQST_A"),
        reportRepo: ReportRepoFake = ReportRepoFake(existing = null),
        codes: Map<String, Boolean>? = activeCodes
    ) = TstResampleInnerService(
        tstResampleInnerRepository = resampleRepo,
        tstItemCustomRepository = itemRepo(itemStatus),
        tstReportInnerRepository = reportRepo,
        baseServicePort = basePort(codes)
    )

    // ---------- 정상 경로 ----------

    @Test
    fun `정상 요청이면 리샘플을 저장하고 결과 테이블 행이 없으면 키만으로 만든다`() = runTest {
        val resampleRepo = ResampleRepoFake()
        val reportRepo = ReportRepoFake(existing = null)

        val response = service(resampleRepo = resampleRepo, reportRepo = reportRepo)
            .upsertResample(tstReqDt, tstReqNo, tstCd, command)

        assertEquals(listOf(command), resampleRepo.upserts)
        assertEquals("RSMP_DF", response.resampleCd)
        assertEquals(tstReqNo, response.tstReqNo)

        assertEquals(1, reportRepo.upserts.size)
        val reportCmd = reportRepo.upserts.single()
        assertEquals(Triple(tstReqDt, tstReqNo, tstCd), Triple(reportCmd.tstReqDt, reportCmd.tstReqNo, reportCmd.tstCd))
        assertEquals("LIMS", reportCmd.updater)
        // 키 외의 결과 필드는 채우지 않는다 (결과가 아니라 목록 노출용 빈 행)
        assertNull(reportCmd.rstTxt)
        assertNull(reportCmd.limsRcvDtime)
        assertNull(reportCmd.transmissionId)
    }

    @Test
    fun `결과 테이블 행이 이미 있으면 건드리지 않는다`() = runTest {
        val reportRepo = ReportRepoFake(existing = reportInfo(tstReqDt, tstReqNo, tstCd))

        service(reportRepo = reportRepo).upsertResample(tstReqDt, tstReqNo, tstCd, command)

        assertTrue(reportRepo.upserts.isEmpty(), "기존 결과 행이 있으면 upsert 하지 않아야 한다")
    }

    @Test
    fun `같은 키가 다시 들어오면 예외 없이 다시 upsert 한다`() = runTest {
        val resampleRepo = ResampleRepoFake()
        val reportRepo = ReportRepoFake(existing = null)
        val svc = service(resampleRepo = resampleRepo, reportRepo = reportRepo)

        svc.upsertResample(tstReqDt, tstReqNo, tstCd, command)
        svc.upsertResample(tstReqDt, tstReqNo, tstCd, command.copy(resampleCd = "RSMP_GZ"))

        assertEquals(listOf("RSMP_DF", "RSMP_GZ"), resampleRepo.upserts.map { it.resampleCd })
        assertEquals(1, reportRepo.upserts.size, "결과 행은 첫 번째 호출에서만 만들어져야 한다")
    }

    @Test
    fun `취소가 아닌 진행 상태의 검사항목은 허용한다`() = runTest {
        val resampleRepo = ResampleRepoFake()

        service(resampleRepo = resampleRepo, itemStatus = TstItemStatusResponse(tstReqStatCd = "RQST_T"))
            .upsertResample(tstReqDt, tstReqNo, tstCd, command)

        assertEquals(1, resampleRepo.upserts.size)
    }

    // ---------- memo ----------

    @Test
    fun `memo가 있으면 그대로 저장한다`() = runTest {
        val resampleRepo = ResampleRepoFake()

        service(resampleRepo = resampleRepo)
            .upsertResample(tstReqDt, tstReqNo, tstCd, command.copy(memo = "검체 용혈"))

        assertEquals("검체 용혈", resampleRepo.upserts.single().memo)
    }

    @Test
    fun `memo가 공백만이면 null로 정규화해 기존 메모가 유지되게 한다`() = runTest {
        val resampleRepo = ResampleRepoFake()

        service(resampleRepo = resampleRepo)
            .upsertResample(tstReqDt, tstReqNo, tstCd, command.copy(memo = "   "))

        assertNull(resampleRepo.upserts.single().memo)
    }

    @Test
    fun `memo가 500자를 넘으면 400 예외이고 저장하지 않는다`() = runTest {
        val resampleRepo = ResampleRepoFake()
        val reportRepo = ReportRepoFake(existing = null)

        assertFailsWith<IllegalArgumentException> {
            service(resampleRepo = resampleRepo, reportRepo = reportRepo)
                .upsertResample(tstReqDt, tstReqNo, tstCd, command.copy(memo = "가".repeat(501)))
        }

        assertTrue(resampleRepo.upserts.isEmpty())
        assertTrue(reportRepo.upserts.isEmpty())
    }

    @Test
    fun `memo가 정확히 500자면 허용한다`() = runTest {
        val resampleRepo = ResampleRepoFake()

        service(resampleRepo = resampleRepo)
            .upsertResample(tstReqDt, tstReqNo, tstCd, command.copy(memo = "가".repeat(500)))

        assertEquals(500, resampleRepo.upserts.single().memo!!.length)
    }

    // ---------- 거부 경로 ----------

    @Test
    fun `사유코드가 목록에 없으면 400 예외이고 아무것도 저장하지 않는다`() = runTest {
        val resampleRepo = ResampleRepoFake()
        val reportRepo = ReportRepoFake(existing = null)

        val ex = assertFailsWith<IllegalArgumentException> {
            service(resampleRepo = resampleRepo, reportRepo = reportRepo)
                .upsertResample(tstReqDt, tstReqNo, tstCd, command.copy(resampleCd = "RSMP_XX"))
        }

        assertTrue(ex.message!!.contains("RSMP_XX"))
        assertTrue(resampleRepo.upserts.isEmpty())
        assertTrue(reportRepo.upserts.isEmpty())
    }

    @Test
    fun `사용중지된 사유코드는 거부한다`() = runTest {
        val resampleRepo = ResampleRepoFake()

        assertFailsWith<IllegalArgumentException> {
            service(resampleRepo = resampleRepo, codes = mapOf("RSMP_DF" to false))
                .upsertResample(tstReqDt, tstReqNo, tstCd, command)
        }

        assertTrue(resampleRepo.upserts.isEmpty())
    }

    @Test
    fun `사유코드 목록 조회에 실패하면 코드 오류가 아닌 500 예외로 올린다`() = runTest {
        val resampleRepo = ResampleRepoFake()

        assertFailsWith<IllegalStateException> {
            service(resampleRepo = resampleRepo, codes = null)
                .upsertResample(tstReqDt, tstReqNo, tstCd, command)
        }

        assertTrue(resampleRepo.upserts.isEmpty())
    }

    @Test
    fun `검사항목이 없으면 400 예외`() = runTest {
        val resampleRepo = ResampleRepoFake()

        val ex = assertFailsWith<IllegalArgumentException> {
            service(resampleRepo = resampleRepo, itemStatus = null)
                .upsertResample(tstReqDt, tstReqNo, tstCd, command)
        }

        assertTrue(ex.message!!.contains("not found"))
        assertTrue(resampleRepo.upserts.isEmpty())
    }

    @Test
    fun `취소된 검사항목이면 거부하고 아무것도 저장하지 않는다`() = runTest {
        val resampleRepo = ResampleRepoFake()
        val reportRepo = ReportRepoFake(existing = null)

        assertFailsWith<IllegalArgumentException> {
            service(resampleRepo = resampleRepo, itemStatus = TstItemStatusResponse(tstReqStatCd = "RQST_C"), reportRepo = reportRepo)
                .upsertResample(tstReqDt, tstReqNo, tstCd, command)
        }

        assertTrue(resampleRepo.upserts.isEmpty())
        assertTrue(reportRepo.upserts.isEmpty())
    }

    // ---------- 조회 ----------

    @Test
    fun `조회는 저장소 결과를 그대로 응답으로 바꾼다`() = runTest {
        val resampleRepo = ResampleRepoFake()
        val svc = service(resampleRepo = resampleRepo)

        assertNull(svc.getResample(tstReqDt, tstReqNo, tstCd))
        svc.upsertResample(tstReqDt, tstReqNo, tstCd, command)
        assertEquals("RSMP_DF", svc.getResample(tstReqDt, tstReqNo, tstCd)?.resampleCd)
    }

    // ---------- helpers ----------

    companion object {
        fun sysCode(cd: String, useYn: Boolean) = BaseSysCodeResponse(
            cd = cd, cdNm = cd, cdDesc = null, cateCd = "RSMP", depth = 1, upCd = "RSMP", sortOrder = 0,
            etc1 = null, etc2 = null, etc3 = null, remark = null, useYn = useYn,
            creator = "test", createDtime = LocalDateTime.MIN, updater = "test", updateDtime = LocalDateTime.MIN
        )

        fun reportInfo(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String) = TstReportInfo(
            tstReportId = "report-id", tstReqDt = tstReqDt, tstReqNo = tstReqNo, tstCd = tstCd,
            transmissionId = null, memo = null, limsRcvDtime = null, rstShort = null, rstTxt = null,
            atchGrupId = null, rstUrl = null, deliveryYn = false, deliveryCd = null, deliveryDtime = null, deliverer = null,
            creator = "test", createDtime = LocalDateTime.MIN, updater = "test", updateDtime = LocalDateTime.MIN
        )
    }
}
