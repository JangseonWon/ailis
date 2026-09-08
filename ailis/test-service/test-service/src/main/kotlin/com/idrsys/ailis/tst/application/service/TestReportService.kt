package com.idrsys.ailis.tst.application.service

import com.idrsys.ailis.tst.adapter.external.BaseServiceClient
import com.idrsys.ailis.tst.adapter.external.ReqServiceClient
import com.idrsys.ailis.tst.application.dto.*
import com.idrsys.ailis.tst.application.mapper.TestReportCommandMapper
import com.idrsys.ailis.tst.application.mapper.TestReportMapper
import com.idrsys.ailis.tst.application.required.external.SalesServicePort
import com.idrsys.ailis.tst.application.required.repository.TestReportRepository
import com.idrsys.ailis.tst.application.usecase.TestReportUseCase
import com.idrsys.ailis.tst.domain.model.TestReport
import org.springframework.core.io.FileSystemResource
import org.springframework.core.io.Resource
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.nio.file.Paths
import java.time.LocalDateTime

/**
 * 검사결과 보고서 Service
 */
@Service
class TestReportService(
    private val testReportRepository: TestReportRepository,
    private val testReportMapper: TestReportMapper,
    private val commandMapper: TestReportCommandMapper,
    private val baseServiceClient: BaseServiceClient,
    private val salesServiceClient: SalesServicePort,
    private val reqServiceClient: ReqServiceClient,
) : TestReportUseCase {

    /**
     * 거래처/재수탁거래처 자동완성 미선택(자유 입력) 시 이름 키워드로 후보 코드 목록을 조회해 검색조건에 반영
     * 키워드는 있는데 일치하는 후보가 없으면 검색 자체가 무의미하므로 null 반환(빈 결과 처리용)
     */
    private suspend fun enrichSearchParam(params: TestResultSearchParam): TestResultSearchParam? {
        var directAcctCds: List<String>? = null
        var custCds: List<String>? = null

        if (!params.directAcctCdNm.isNullOrBlank()) {
            directAcctCds = salesServiceClient.getCustCdsByCdNm(params.directAcctCdNm)
            if (directAcctCds.isEmpty()) return null
        }

        if (!params.custCdNm.isNullOrBlank()) {
            custCds = salesServiceClient.getCustCdsByCdNm(params.custCdNm)
            if (custCds.isEmpty()) return null
        }

        return if (directAcctCds == null && custCds == null) {
            params
        } else {
            params.copy(directAcctCds = directAcctCds, custCds = custCds)
        }
    }

    @Transactional(readOnly = true)
    override suspend fun searchTestResults(params: TestResultSearchParam): Page<TestResultListResponse> {
        val finalParams = enrichSearchParam(params)
            ?: return PageImpl(emptyList(), PageRequest.of(params.page, params.size), 0)

        val rerDeptCd = baseServiceClient
            .getSysCodesByCateCd("RERDPT")
            .firstOrNull()
            ?.etc1

        val page = testReportRepository.searchTestResults(finalParams, rerDeptCd)
        val results = page.content

        if (results.isEmpty()) return page

        val allCustCds = (results.map { it.custCd } + results.map { it.directAcctCd })
            .filterNotNull()
            .distinct()

        val custMap = salesServiceClient.findCustNmByCustCd(allCustCds)

        val reqStatNameByCd = baseServiceClient.getSysCodesByCateCd("RQST")
            .associate { it.cd to it.cdNm }

        results.forEach { row ->
            row.custNm = row.custCd?.let { custMap[it]?.custNm }
            row.directAcctNm = row.directAcctCd?.let { custMap[it]?.custNm }
            row.tstReqStatNm = row.tstReqStatCd?.let { reqStatNameByCd[it] ?: it }
        }

        return page
    }

    @Transactional(readOnly = true)
    override suspend fun getTestReport(reportId: String): TestResultDetailResponse {
        val report = testReportRepository.findById(reportId)
            ?: throw NoSuchElementException("Test report not found: $reportId")
        return testReportMapper.toDetailResponse(report)
    }

    @Transactional
    override suspend fun registerTestReport(
        request: TestReportRegisterRequest,
        adminId: String
    ): String {
        // 중복 체크
        val existing = testReportRepository.findByReqAndTestCode(
            request.tstReqDt,
            request.tstReqNo,
            request.tstCd
        )
        if (existing != null) {
            throw IllegalStateException(
                "Test report already exists for req: ${request.tstReqDt}/${request.tstReqNo}/${request.tstCd}"
            )
        }

        val command = commandMapper.toCreateCommand(request)
        val now = LocalDateTime.now()
        val report = TestReport.create(command, adminId, now)

        val saved = testReportRepository.save(report)
        return saved.tstReportId ?: throw IllegalStateException("Failed to save test report")
    }

    @Transactional
    override suspend fun updateTestReport(
        reportId: String,
        request: TestReportUpdateRequest,
        adminId: String
    ): TestResultDetailResponse {
        // 1. reportId로 기존 report 정보 가져오기
        val report = testReportRepository.findById(reportId)
            ?: throw NoSuchElementException("Test report not found: $reportId")

        // 2. report를 수정/저장
        val saved = testReportRepository.save(report.apply {
            update(commandMapper.toUpdateCommand(request), adminId, LocalDateTime.now())
        })

        // 3. req-service Inner API 호출(tstItem, patient 수정)
        reqServiceClient.updateTstItemStatus(
            tstReqDt = saved.tstReqDt,
            tstReqNo = saved.tstReqNo,
            tstCd = saved.tstCd,
            statusCd = "RQST_F",
            updater = adminId
        )

        // 4. history 저장
        val hist = testReportMapper.toDomain(report, request.memo ?: "").apply { setAsNew() }
        testReportRepository.saveTestReportHistory(hist)

        return testReportMapper.toDetailResponse(saved)
    }

    @Transactional
    override suspend fun deliverReport(
        reportId: String,
        deliveryCd: String,
        adminId: String
    ): DeliveryResult {
        val report = testReportRepository.findById(reportId)
            ?: throw NoSuchElementException("Test report not found: $reportId")

        val now = LocalDateTime.now()
        report.deliver(
            deliveryCd = deliveryCd,
            deliverer = adminId,
            deliveryDtime = now,
            updater = adminId,
            updateDtime = now
        )

        testReportRepository.save(report)

        return DeliveryResult(
            success = true,
            deliveryDtime = now,
            message = "Report delivered successfully"
        )
    }

    @Transactional(readOnly = true)
    override suspend fun getReportFile(reportId: String): Resource {
        val report = testReportRepository.findById(reportId)
            ?: throw NoSuchElementException("Test report not found: $reportId")

        val filePath = report.atchGrupId // rstFilePath -> atchGrupId 임시 변경
            ?: throw IllegalStateException("No file path for report: $reportId")

        val fileSystemPath = Paths.get("/var/data/reports", filePath)
        val resource = FileSystemResource(fileSystemPath)

        if (!resource.exists()) {
            throw NoSuchElementException("Report file not found: $filePath")
        }

        return resource
    }

    @Transactional
    override suspend fun deleteTestReport(reportId: String, adminId: String) {
        val report = testReportRepository.findById(reportId)
            ?: throw NoSuchElementException("Test report not found: $reportId")

        testReportRepository.deleteById(reportId)
    }

    @Transactional(readOnly = true)
    override suspend fun getTestResultExcel(params: TestResultSearchParam): List<TestResultExcelResponse> {
        val finalParams = enrichSearchParam(params) ?: return emptyList()

        val rerDeptCd = baseServiceClient
            .getSysCodesByCateCd("RERDPT")
            .firstOrNull()
            ?.etc1

        val results = testReportRepository.findTestResultsForExcel(finalParams, rerDeptCd)

        if (results.isEmpty()) return emptyList()

        val allCustCds = (results.map { it.custCd } + results.map { it.directAcctCd })
            .filterNotNull()
            .distinct()

        val custMap = salesServiceClient.findCustNmByCustCd(allCustCds)

        val reqStatNameByCd = baseServiceClient.getSysCodesByCateCd("RQST")
            .associate { it.cd to it.cdNm }

        return results.map { row ->
            TestResultExcelResponse(
                reqStatNm = row.tstReqStatCd?.let { reqStatNameByCd[it] ?: it },
                tstReqDt = row.tstReqDt,
                tstReqNo = row.tstReqNo.toString(),
                patientNm = row.patientNm,
                hospChartNo = row.hospChartNo,
                tstCd = row.tstCd,
                tstNm = row.tstNm,
                directAcctNm = row.directAcctCd?.let { custMap[it]?.custNm },
                custNm = row.custCd?.let { custMap[it]?.custNm },
                genomeRegNo = row.genomeRegNo,
                deliveryYn = if (row.deliveryYn) "Y" else "N",
                tstTatDt = row.tstTatDt,
                limsTatDt = row.limsTatDt,
                limsRcvDtime = row.limsRcvDtime,
            )
        }
    }
}
