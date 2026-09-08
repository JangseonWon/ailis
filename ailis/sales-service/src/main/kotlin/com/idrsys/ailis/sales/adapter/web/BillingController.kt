package com.idrsys.ailis.sales.adapter.web

import com.idrsys.ailis.sales.shared.vo.AuthenticationAdmin
import com.idrsys.ailis.sales.application.dto.request.billing.AgingAnalysisSearchParam
import com.idrsys.ailis.sales.application.dto.request.billing.BillingRequestSearchParam
import com.idrsys.ailis.sales.application.dto.request.billing.CreateDemandCommand
import com.idrsys.ailis.sales.application.dto.request.billing.DemandBaseSearchParam
import com.idrsys.ailis.sales.application.dto.request.billing.toDemandSearchParam
import com.idrsys.ailis.sales.application.dto.request.billing.CLCD
import com.idrsys.ailis.sales.application.dto.request.billing.RecalculateBillingCommand
import com.idrsys.ailis.sales.application.dto.request.billing.SendSalesStatementBatchCommand
import com.idrsys.ailis.sales.application.dto.request.billing.UpdateDemandMemoCommand
import com.idrsys.ailis.sales.application.dto.response.AgingAnalysisResponse
import com.idrsys.ailis.sales.application.dto.response.RecalculateBillingResponse
import com.idrsys.ailis.sales.application.dto.response.SalesSlipProgress
import com.idrsys.ailis.sales.application.dto.response.SendSalesStatementBatchResponse
import com.idrsys.ailis.sales.application.dto.response.UpdateDemandMemoResponse
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import com.idrsys.ailis.sales.application.dto.response.BillingRequestDomesticExcelRow
import com.idrsys.ailis.sales.application.dto.response.BillingRequestForeignExcelRow
import com.idrsys.ailis.sales.application.dto.response.BillingRequestResponse
import com.idrsys.ailis.sales.application.dto.response.CancelDemandResponse
import com.idrsys.ailis.sales.application.dto.response.CreateDemandResponse
import com.idrsys.ailis.sales.application.dto.response.DemandResponse
import com.idrsys.ailis.sales.application.usecase.billing.BillingCommandUseCase
import com.idrsys.ailis.sales.application.usecase.billing.BillingQueryUseCase
import com.idrsys.reactive.excel.ReactiveExcelWriter
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

/**
 * Billing Controller
 *
 * REST API endpoints for billing management (청구 관리)
 */
@Tag(name = "Billing", description = "청구 관리 API")
@RestController
@RequestMapping("/api/billing")
class BillingController(
    private val billingCommandUseCase: BillingCommandUseCase,
    private val billingQueryUseCase: BillingQueryUseCase,
    private val excelWriter: ReactiveExcelWriter,
) {

    /**
     * Create demand (청구서 생성 마감)
     *
     * @param request CreateDemandCommand
     * @param auth Authenticated admin from JWT token
     * @return CreateDemandResponse with created demand ID
     */
    @Operation(summary = "청구서 생성", description = "미청구 건을 마감하여 청구서 생성")
    @PostMapping("/demands")
    @ResponseStatus(HttpStatus.CREATED)
    suspend fun createDemand(
        @RequestBody request: CreateDemandCommand,
        @Parameter(hidden = true) @JwtAuthorization auth: AuthenticationAdmin
    ): CreateDemandResponse {
        return billingCommandUseCase.createDemand(request, auth.adminId)
    }

    /**
     * Cancel demand (청구 취소)
     *
     * @param demandId Demand ID to cancel
     * @param auth Authenticated admin from JWT token
     * @return CancelDemandResponse with cancelled flag
     */
    @Operation(summary = "청구서 취소", description = "청구 마감 취소 (매출전표 생성 전에만 가능)")
    @DeleteMapping("/demands/{demandId}")
    suspend fun cancelDemand(
        @PathVariable demandId: String,
        @Parameter(hidden = true) @JwtAuthorization auth: AuthenticationAdmin
    ): CancelDemandResponse {
        return billingCommandUseCase.cancelDemand(demandId, auth.adminId)
    }

    @Operation(summary = "매출전표 배치 생성 (SSE 스트림)", description = "선택한 청구 건을 건별 ERP 전송, 진행상황을 SSE로 전달")
    @PostMapping("/demands/sales-statements/batch", produces = [org.springframework.http.MediaType.TEXT_EVENT_STREAM_VALUE])
    fun sendSalesStatementBatch(
        @RequestBody command: SendSalesStatementBatchCommand,
        @Parameter(hidden = true) @JwtAuthorization auth: AuthenticationAdmin
    ): Flow<SalesSlipProgress> {
        return billingCommandUseCase.sendSalesStatementBatchFlow(command, auth.adminId)
    }

    /**
     * Get demand list (청구 리스트 조회 - 전체)
     *
     * Returns unified DemandResponse type for both SETTLED and UNSETTLED cases
     * Includes both domestic and foreign accounts (frgnAcctYn = null)
     *
     * @param searchParam DemandBaseSearchParam (without frgnAcctYn)
     * @return Flow of DemandResponse
     */
    @Operation(summary = "청구 리스트 조회", description = "전체 청구 리스트 조회 (국내+해외)")
    @GetMapping("/demands")
    fun getDemandList(
        @ParameterObject searchParam: DemandBaseSearchParam,
    ): Flow<DemandResponse> {
        return billingQueryUseCase.getDemandList(searchParam.toDemandSearchParam(frgnAcctYn = null))
    }

    /**
     * Get domestic demand list (국내 청구 리스트 조회)
     *
     * Returns DemandResponse for domestic accounts only (frgnAcctYn = false)
     *
     * @param searchParam DemandBaseSearchParam (without frgnAcctYn)
     * @return Flow of DemandResponse
     */
    @Operation(summary = "국내 청구 리스트 조회", description = "국내 거래처 청구 리스트 조회")
    @GetMapping("/demands/domestic")
    fun getDemandListDomestic(
        @ParameterObject searchParam: DemandBaseSearchParam,
    ): Flow<DemandResponse> {
        return billingQueryUseCase.getDemandList(searchParam.toDemandSearchParam(frgnAcctYn = false))
    }

    /**
     * Get foreign demand list (해외 청구 리스트 조회)
     *
     * Returns DemandResponse for foreign accounts only (frgnAcctYn = true)
     *
     * @param searchParam DemandBaseSearchParam (without frgnAcctYn)
     * @return Flow of DemandResponse
     */
    @Operation(summary = "해외 청구 리스트 조회", description = "해외 거래처 청구 리스트 조회")
    @GetMapping("/demands/foreign")
    fun getDemandListForeign(
        @ParameterObject searchParam: DemandBaseSearchParam,
    ): Flow<DemandResponse> {
        return billingQueryUseCase.getDemandList(searchParam.toDemandSearchParam(frgnAcctYn = true))
    }

    /**
     * Get billing request details (의뢰내역 조회)
     *
     * @param searchParam BillingRequestSearchParam
     * @return Flow of BillingRequestResponse
     */
    @Operation(summary = "청구수가 재마감", description = "검색 기간 CLCD_Y 의뢰 기준으로 sbl_demand 재산출 (tst-item 미변경)")
    @PostMapping("/demands/recalculate")
    suspend fun recalculateBillingDemands(
        @RequestBody command: RecalculateBillingCommand,
        @Parameter(hidden = true) @JwtAuthorization auth: AuthenticationAdmin
    ): RecalculateBillingResponse {
        return billingCommandUseCase.recalculateBillingDemands(command, auth.adminId)
    }

    @Operation(summary = "의뢰내역 페이징 조회", description = "청구 대상 의뢰내역 페이징 조회")
    @GetMapping("/requests")
    suspend fun getBillingRequestsPage(
        @ParameterObject searchParam: BillingRequestSearchParam,
        @ParameterObject pageable: Pageable
    ): Page<BillingRequestResponse> {
        return billingQueryUseCase.getBillingRequestsPage(searchParam, pageable.pageNumber, pageable.pageSize)
    }

    @Operation(summary = "의뢰내역 전체 조회", description = "청구 대상 의뢰내역 전체 조회 (해외/환율 적용용)")
    @GetMapping("/requests/all")
    fun getBillingRequestsAll(
        @ParameterObject searchParam: BillingRequestSearchParam
    ): Flow<BillingRequestResponse> {
        return billingQueryUseCase.getBillingRequests(searchParam)
    }

    @Operation(summary = "청구 메모 수정", description = "마감된 청구 건의 메모를 수정")
    @PatchMapping("/demands/{demandId}/memo")
    suspend fun updateDemandMemo(
        @PathVariable demandId: String,
        @RequestBody command: UpdateDemandMemoCommand,
        @Parameter(hidden = true) @JwtAuthorization auth: AuthenticationAdmin
    ): UpdateDemandMemoResponse {
        return billingCommandUseCase.updateDemandMemo(demandId, command, auth.adminId)
    }

    @Operation(summary = "국내 청구리스트 Excel 다운로드")
    @GetMapping("/demands/domestic/excel")
    suspend fun downloadDomesticDemandExcel(
        @ParameterObject @Parameter(hidden = true) searchParam: DemandBaseSearchParam
    ): ResponseEntity<Flow<DataBuffer>> {
        val rows = billingQueryUseCase.getDomesticDemandsForExcel(searchParam.toDemandSearchParam(frgnAcctYn = false))
        val filename = URLEncoder.encode("청구리스트_${LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))}.xlsx", StandardCharsets.UTF_8.toString())
        val excelFlow = excelWriter.generateExcel(rows, com.idrsys.ailis.sales.application.dto.response.DemandDomesticExcelRow::class, "청구리스트")
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''$filename")
            .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            .header("Access-Control-Expose-Headers", "Content-Disposition")
            .body(excelFlow)
    }

    @Operation(summary = "해외 청구리스트 Excel 다운로드")
    @GetMapping("/demands/foreign/excel")
    suspend fun downloadForeignDemandExcel(
        @ParameterObject @Parameter(hidden = true) searchParam: DemandBaseSearchParam
    ): ResponseEntity<Flow<DataBuffer>> {
        val rows = billingQueryUseCase.getForeignDemandsForExcel(searchParam.toDemandSearchParam(frgnAcctYn = true))
        val filename = URLEncoder.encode("청구리스트_${LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))}.xlsx", StandardCharsets.UTF_8.toString())
        val excelFlow = excelWriter.generateExcel(rows, com.idrsys.ailis.sales.application.dto.response.DemandForeignExcelRow::class, "청구리스트")
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''$filename")
            .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            .header("Access-Control-Expose-Headers", "Content-Disposition")
            .body(excelFlow)
    }

    @Operation(summary = "의뢰내역 Excel 다운로드")
    @GetMapping("/requests/excel")
    suspend fun downloadBillingRequestExcel(
        @ParameterObject @Parameter(hidden = true) searchParam: BillingRequestSearchParam
    ): ResponseEntity<Flow<DataBuffer>> {
        val filename = URLEncoder.encode("의뢰내역_${LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))}.xlsx", StandardCharsets.UTF_8.toString())
        return if (searchParam.frgnAcctYn) {
            val rows = billingQueryUseCase.getBillingRequestsForeignForExcel(searchParam)
            val excelFlow = excelWriter.generateExcel(rows, BillingRequestForeignExcelRow::class, "의뢰내역")
            ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''$filename")
                .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .header("Access-Control-Expose-Headers", "Content-Disposition")
                .body(excelFlow)
        } else {
            val rows = billingQueryUseCase.getBillingRequestsDomesticForExcel(searchParam)
            val excelFlow = excelWriter.generateExcel(rows, BillingRequestDomesticExcelRow::class, "의뢰내역")
            ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''$filename")
                .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
                .header("Access-Control-Expose-Headers", "Content-Disposition")
                .body(excelFlow)
        }
    }

    @Operation(summary = "채권연령 분석 조회", description = "대표거래처별 월별 청구/수금/미수금 분석")
    @GetMapping("/aging-analysis")
    suspend fun getAgingAnalysis(
        @ParameterObject searchParam: AgingAnalysisSearchParam
    ): List<AgingAnalysisResponse> {
        return billingQueryUseCase.getAgingAnalysis(searchParam)
    }

    @Operation(summary = "채권연령 분석 Excel 다운로드")
    @GetMapping("/aging-analysis/excel")
    suspend fun downloadAgingAnalysisExcel(
        @ParameterObject @Parameter(hidden = true) searchParam: AgingAnalysisSearchParam
    ): ResponseEntity<Flow<DataBuffer>> {
        val data = billingQueryUseCase.getAgingAnalysis(searchParam)
        val filename = URLEncoder.encode("채권연령분석_${LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))}.xlsx", StandardCharsets.UTF_8.toString())

        // 동적 월 컬럼을 포함한 엑셀 생성: Apache POI 직접 사용
        val workbook = org.apache.poi.xssf.streaming.SXSSFWorkbook()
        val sheet = workbook.createSheet("채권연령분석")

        // 월 목록 생성
        val months = mutableListOf<String>()
        var current = searchParam.startMonth
        while (!current.isAfter(searchParam.endMonth)) {
            months.add(current.toString())
            current = current.plusMonths(1)
        }

        // 헤더 행
        val headerRow = sheet.createRow(0)
        var colIdx = 0
        headerRow.createCell(colIdx++).setCellValue("고객코드")
        headerRow.createCell(colIdx++).setCellValue("고객명")
        months.forEach { m -> headerRow.createCell(colIdx++).setCellValue(m) }
        headerRow.createCell(colIdx++).setCellValue("기간내 평균매출액")
        headerRow.createCell(colIdx++).setCellValue("기간내 평균수금액")
        headerRow.createCell(colIdx).setCellValue("현재 미수금")

        // 데이터 행
        data.forEachIndexed { rowIdx, row ->
            val dataRow = sheet.createRow(rowIdx + 1)
            var ci = 0
            dataRow.createCell(ci++).setCellValue(row.rprsCustCd)
            dataRow.createCell(ci++).setCellValue(row.rprsCustNm)
            months.forEach { m ->
                dataRow.createCell(ci++).setCellValue((row.monthlyDemands[m] ?: java.math.BigDecimal.ZERO).toDouble())
            }
            dataRow.createCell(ci++).setCellValue(row.avgDemandCharge.toDouble())
            dataRow.createCell(ci++).setCellValue(row.avgCollectAmt.toDouble())
            dataRow.createCell(ci).setCellValue(row.currentBalance.toDouble())
        }

        val outputStream = java.io.ByteArrayOutputStream()
        workbook.write(outputStream)
        workbook.close()

        val buffer = org.springframework.core.io.buffer.DefaultDataBufferFactory().wrap(outputStream.toByteArray())
        val excelFlow = kotlinx.coroutines.flow.flowOf(buffer)

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''$filename")
            .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            .header("Access-Control-Expose-Headers", "Content-Disposition")
            .body(excelFlow)
    }
}
