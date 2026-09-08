package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.PatientInfo
import com.idrsys.ailis.req.application.dto.query.TstResampleInfo
import com.idrsys.ailis.req.application.dto.request.tstRequest.RefItemSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstRequest.TstRequestSaveCommand
import com.idrsys.ailis.req.application.dto.request.tstResample.ResampleOrderCommand
import com.idrsys.ailis.req.application.dto.response.TstRequestSaveResponse
import com.idrsys.ailis.req.application.dto.response.inner.BaseDepartmentResponse
import com.idrsys.ailis.req.application.dto.response.inner.SalesCustBasicResponse
import com.idrsys.ailis.req.application.required.external.BaseServicePort
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.ailis.req.application.required.repository.patient.PatientCustomRepository
import com.idrsys.ailis.req.application.required.repository.reqNoMst.ReqNoMstRepository
import com.idrsys.ailis.req.application.required.repository.spcm.SpcmCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstItem.TstItemCustomRepository
import com.idrsys.ailis.req.application.required.repository.tstResample.ResampleOrderRepository
import com.idrsys.ailis.req.application.required.repository.tstResample.TstResampleInnerRepository
import com.idrsys.ailis.req.application.usecase.TstRequestUseCase
import com.idrsys.ailis.req.support.unsupported
import com.idrsys.web.exception.UserDefinedException
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * ResampleOrderService 케이스별 검증.
 *
 * 고정해야 할 핵심 규칙:
 * - TA0093 은 서버가 원 의뢰 15자리로 강제하고, 클라이언트가 보낸 TA0093 은 버린다
 * - 리샘플 요청이 없는 항목·이미 재의뢰된 항목은 400 으로 거부하고 저장하지 않는다
 * - 변하지 않는 정보는 원 의뢰에서 복사하고, 채취 정보는 입력값을 쓴다
 */
class ResampleOrderServiceTest {

    private val srcDt = LocalDate.of(2026, 9, 3)
    private val srcNo = 1715068L
    private val tstCd = "N006"
    private val originKey = "202609031715068"
    private val command = ResampleOrderCommand(
        srcTstReqDt = srcDt,
        srcTstReqNo = srcNo,
        tstCd = tstCd,
        spcmTakeDt = LocalDate.of(2026, 9, 4),
        spcmCnt = 2,
        memo = "재채취 요청 건",
    )

    // ---------- fakes ----------

    private class SaveCaptor : TstRequestUseCase by unsupported<TstRequestUseCase>() {
        val saved = mutableListOf<TstRequestSaveCommand>()
        override suspend fun saveTstRequest(command: TstRequestSaveCommand, creator: String): TstRequestSaveResponse {
            saved += command
            return TstRequestSaveResponse(patientId = "new-patient", tstReqDt = command.tstReqDt, tstReqNo = command.tstReqNo)
        }
    }

    private fun patientRepo(patient: PatientInfo?) =
        object : PatientCustomRepository by unsupported<PatientCustomRepository>() {
            override suspend fun findPatientByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long) = patient
        }

    private fun itemRepo(spcmCd: String?, exists: Boolean = true) =
        object : TstItemCustomRepository by unsupported<TstItemCustomRepository>() {
            override suspend fun findTstItemByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String) =
                if (exists) tstItemInfo(tstReqDt, tstReqNo, tstCd, spcmCd) else null
        }

    private fun resampleRepo(hasResample: Boolean) =
        object : TstResampleInnerRepository by unsupported<TstResampleInnerRepository>() {
            override suspend fun findByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): TstResampleInfo? =
                if (hasResample) resampleInfo(tstReqDt, tstReqNo, tstCd) else null
        }

    private fun orderRepo(alreadyOrdered: Boolean) = object : ResampleOrderRepository {
        var lastQuery: Pair<String, String>? = null
        override suspend fun existsResampleOrder(originKey: String, tstCd: String): Boolean {
            lastQuery = originKey to tstCd
            return alreadyOrdered
        }
    }

    private fun salesPort(bz: String?) =
        object : SalesServicePort by unsupported<SalesServicePort>() {
            override suspend fun getCustList(custCdNm: String?, bzoffiCd: String?, custCds: List<String>?): List<SalesCustBasicResponse>? =
                listOf(SalesCustBasicResponse(custCd = custCds!!.first(), directAcctCd = null, custNm = "테스트고객", telNo = null, branchCd = null, bzoffiCd = bz))
        }

    private fun basePort(branchBcd: String?) =
        object : BaseServicePort by unsupported<BaseServicePort>() {
            override suspend fun findDepartmentById(departmentId: String?): BaseDepartmentResponse? =
                departmentResponse(departmentId!!, branchBcd)
        }

    private val reqNoRepo = object : ReqNoMstRepository {
        override suspend fun getNextTstReqNo(targetDt: LocalDate, bzoffiCd: String): Long = 1715001L
    }

    private fun spcmRepo(representative: String?) =
        object : SpcmCustomRepository by unsupported<SpcmCustomRepository>() {
            override suspend fun findRepresentativeSpcmCdByTstCd(tstCd: String): String? = representative
        }

    private fun service(
        captor: SaveCaptor = SaveCaptor(),
        patient: PatientInfo? = patientInfo(),
        itemSpcmCd: String? = "SPC_WB",
        itemExists: Boolean = true,
        hasResample: Boolean = true,
        alreadyOrdered: Boolean = false,
        representativeSpcm: String? = "SPC_REP",
        bzoffiCd: String? = "B0171",
        branchBcd: String? = "171",
    ) = ResampleOrderService(
        patientCustomRepository = patientRepo(patient),
        tstItemCustomRepository = itemRepo(itemSpcmCd, itemExists),
        tstResampleInnerRepository = resampleRepo(hasResample),
        resampleOrderRepository = orderRepo(alreadyOrdered),
        spcmCustomRepository = spcmRepo(representativeSpcm),
        salesServicePort = salesPort(bzoffiCd),
        baseServicePort = basePort(branchBcd),
        reqNoMstRepository = reqNoRepo,
        tstRequestUseCase = captor,
    )

    // ---------- 정상 경로 ----------

    @Test
    fun `원 의뢰를 복사하고 자동 채번한 저장 커맨드를 만든다`() = runTest {
        val captor = SaveCaptor()

        val response = service(captor = captor).createResampleOrder(command, "A000001")

        val saved = captor.saved.single()
        // 자동 채번 결과 사용
        assertEquals(1715001L, saved.tstReqNo)
        assertEquals(LocalDate.now(), saved.tstReqDt)
        assertEquals(1715001L, response.tstReqNo)
        // 원 의뢰 복사
        assertEquals("CUST01", saved.custCd)
        assertEquals("DA0001", saved.directAcctCd)
        assertEquals("홍길동", saved.patNm)
        assertEquals("GD_FM", saved.patGenderCd)
        assertEquals("CHART-1", saved.hospChartNo)
        assertEquals("RPLC_KO", saved.reportLanCd)
        assertEquals("RQDV_N", saved.tstReqDivCd)
        // 입력값 사용
        assertEquals(LocalDate.of(2026, 9, 4), saved.spcmTakeDt)
        assertEquals(2, saved.spcmCnt)
        assertEquals("재채취 요청 건", saved.memo)
        // 고정 규칙
        assertEquals("RITP_AILIS", saved.tstReqPathCd)
        assertEquals("RQST_S", saved.tstReqStatCd)
        assertEquals("HST_C", saved.hstCd)
        assertEquals("리샘플의뢰", saved.hstMemo)
        assertNull(saved.directAcctBar, "원 검체 바코드는 복사하지 않는다")
        // 검사항목: 대상 검사 하나, 원 항목의 검체코드
        assertEquals(listOf(tstCd to "SPC_WB"), saved.tstItems!!.map { it.tstCd to it.spcmCd })
    }

    @Test
    fun `TA0093 은 원 의뢰 15자리로 서버가 주입한다`() = runTest {
        val captor = SaveCaptor()

        service(captor = captor).createResampleOrder(command, "A000001")

        val ta0093 = captor.saved.single().refItems!!.filter { it.refCd == "TA0093" }
        assertEquals(listOf(originKey), ta0093.map { it.refCont })
    }

    @Test
    fun `클라이언트가 보낸 TA0093 은 버리고 서버 값으로 강제한다`() = runTest {
        val captor = SaveCaptor()
        val forged = command.copy(
            refItems = listOf(
                RefItemSaveCommand("TA0090", "처방번호123"),
                RefItemSaveCommand("TA0093", "999999999999999"), // 위조 시도
            )
        )

        service(captor = captor).createResampleOrder(forged, "A000001")

        val refItems = captor.saved.single().refItems!!
        assertEquals(listOf("처방번호123"), refItems.filter { it.refCd == "TA0090" }.map { it.refCont })
        assertEquals(listOf(originKey), refItems.filter { it.refCd == "TA0093" }.map { it.refCont })
    }

    @Test
    fun `원 항목에 검체코드가 없으면 대표 검체로 폴백한다`() = runTest {
        val captor = SaveCaptor()

        service(captor = captor, itemSpcmCd = null, representativeSpcm = "SPC_REP")
            .createResampleOrder(command, "A000001")

        assertEquals("SPC_REP", captor.saved.single().tstItems!!.single().spcmCd)
    }

    @Test
    fun `진료과와 의사는 입력값이 없으면 원 의뢰 값을 쓴다`() = runTest {
        val captor = SaveCaptor()
        service(captor = captor).createResampleOrder(command.copy(mediSbjtNm = null, drNm = null), "A000001")
        assertEquals("산부인과" to "김의사", captor.saved.single().let { it.mediSbjtNm to it.drNm })

        val captor2 = SaveCaptor()
        service(captor = captor2).createResampleOrder(command.copy(mediSbjtNm = "진단검사의학과", drNm = "박의사"), "A000001")
        assertEquals("진단검사의학과" to "박의사", captor2.saved.single().let { it.mediSbjtNm to it.drNm })
    }

    @Test
    fun `custCd 가 없으면 직접거래처코드로 채번한다`() = runTest {
        val captor = SaveCaptor()

        service(captor = captor, patient = patientInfo(custCd = null)).createResampleOrder(command, "A000001")

        assertEquals("DA0001", captor.saved.single().custCd)
    }

    // ---------- 거부 경로 ----------

    @Test
    fun `원 의뢰가 없으면 400 예외이고 저장하지 않는다`() = runTest {
        val captor = SaveCaptor()
        assertFailsWith<IllegalArgumentException> {
            service(captor = captor, patient = null).createResampleOrder(command, "A000001")
        }
        assertTrue(captor.saved.isEmpty())
    }

    @Test
    fun `원 검사항목이 없으면 400 예외`() = runTest {
        val captor = SaveCaptor()
        assertFailsWith<IllegalArgumentException> {
            service(captor = captor, itemExists = false).createResampleOrder(command, "A000001")
        }
        assertTrue(captor.saved.isEmpty())
    }

    @Test
    fun `리샘플 요청이 없는 항목이면 400 예외`() = runTest {
        val captor = SaveCaptor()
        assertFailsWith<IllegalArgumentException> {
            service(captor = captor, hasResample = false).createResampleOrder(command, "A000001")
        }
        assertTrue(captor.saved.isEmpty())
    }

    @Test
    fun `이미 재의뢰된 항목이면 400 예외`() = runTest {
        val captor = SaveCaptor()
        assertFailsWith<IllegalArgumentException> {
            service(captor = captor, alreadyOrdered = true).createResampleOrder(command, "A000001")
        }
        assertTrue(captor.saved.isEmpty())
    }

    @Test
    fun `영업소코드 조회에 실패하면 UserDefinedException`() = runTest {
        val captor = SaveCaptor()
        assertFailsWith<UserDefinedException> {
            service(captor = captor, bzoffiCd = null).createResampleOrder(command, "A000001")
        }
        assertTrue(captor.saved.isEmpty())
    }

    // ---------- helpers ----------

    companion object {
        fun patientInfo(custCd: String? = "CUST01") = PatientInfo(
            patientId = "patient-1", tstReqDt = LocalDate.of(2026, 9, 3), tstReqNo = 1715068L,
            tstReqPathCd = "RITP_AILIS", tstReqDivCd = "RQDV_N", tstReqStatCd = "RQST_T",
            patNm = "홍길동", patRrn1 = "940101", patGenderCd = "GD_FM",
            patBday = LocalDate.of(1994, 1, 1), patAge = 32, patEmail = null,
            directAcctCd = "DA0001", directAcctBar = "202609031715068", custCd = custCd,
            hospChartNo = "CHART-1", memo = "원 의뢰 메모", reportLanCd = "RPLC_KO", remark = null,
            reqRegYn = false, agmtRegYn = false,
            mediSbjtNm = "산부인과", drNm = "김의사", sikRoom = null,
            spcmTakeDt = LocalDate.of(2026, 9, 2), spcmCnt = 1, atchFileGrupId = null,
            creator = "test", createDtime = LocalDateTime.MIN, updater = "test", updateDtime = LocalDateTime.MIN
        )

        /**
         * TstItemInfo 는 생성자 인자가 많아 리플렉션으로 만들지 않고, 테스트에 필요한 필드만 채운 채
         * 나머지는 코틀린 기본값 없이 직접 나열한다. 필드가 바뀌면 컴파일 에러로 드러난다.
         */
        fun tstItemInfo(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String, spcmCd: String?) =
            com.idrsys.ailis.req.application.dto.query.TstItemInfo(
                tstItemId = "item-1", tstReqDt = tstReqDt, tstReqNo = tstReqNo, tstCd = tstCd,
                tstNm = "테스트검사", tstReqPathCd = "RITP_AILIS", tstReqDivCd = "RQDV_N", tstReqStatCd = "RQST_T",
                spcmCd = spcmCd, spcmNm = null, emerYn = false, retstNum = 0,
                tstStat1Cd = "S1", tstStat2Cd = "S2", tstRstTypeId = "R1",
                insurePrice = java.math.BigDecimal.ZERO, stndPrice = java.math.BigDecimal.ZERO,
                crcyCd = "KRW", demandCharge = java.math.BigDecimal.ZERO,
                supval = java.math.BigDecimal.ZERO, addtax = java.math.BigDecimal.ZERO,
                demandPriceUpdateYn = false, demandPriceUpdateDtime = null,
                closingCd = null, closingDtime = null, exrtId = null,
                closingDemandCharge = null, closingSupval = null, closingAddtax = null,
                chargeChangeCd = null, closingMemo = null, closingUser = null,
                awbNo = null, awbCom = null, limsApplyCd = "LACD_DRAFT", limsApplyDtime = null, tstTatDt = null,
                creator = "test", createDtime = LocalDateTime.MIN, updater = "test", updateDtime = LocalDateTime.MIN
            )

        fun resampleInfo(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String) = TstResampleInfo(
            tstResampleId = "resample-1", tstReqDt = tstReqDt, tstReqNo = tstReqNo, tstCd = tstCd,
            resampleCd = "RSMP_DF", memo = null, resampleReqDtime = LocalDateTime.MIN,
            creator = "LIMS", createDtime = LocalDateTime.MIN, updater = "LIMS", updateDtime = LocalDateTime.MIN
        )

        fun departmentResponse(deptCd: String, branchBcd: String?) = BaseDepartmentResponse(
            deptCd = deptCd, upDeptCd = null, deptNm = "테스트부서", deptAbbrNm = null,
            deptEngNm = null, deptEngAbbrNm = null, deptLvl = 1, sortOrder = 0,
            deptheadId = null, locDivCd = null, deptOpenDt = null, deptCloseDt = null,
            telNo = null, faxNo = null, zipcd = null, addr1 = null, addr2 = null,
            bzoffiCd = deptCd, useYn = true, barcodeStartNo = null, barcodeEndNo = null,
            branchBcd = branchBcd
        )
    }
}
