package com.idrsys.ailis.sales.adapter.web

import com.idrsys.ailis.sales.shared.vo.AuthenticationAdmin
import com.idrsys.ailis.sales.application.dto.request.collection.BankDepositSearchParam
import com.idrsys.ailis.sales.application.dto.request.collection.CardPaymentSearchParam
import com.idrsys.ailis.sales.application.dto.request.collection.CollectionListSearchParam
import com.idrsys.ailis.sales.application.dto.request.collection.CollectionSearchParam
import com.idrsys.ailis.sales.application.dto.request.collection.RegisterCollectionCommand
import com.idrsys.ailis.sales.application.dto.request.collection.RegisterSplitPaymentCommand
import com.idrsys.ailis.sales.application.dto.request.collection.SendCollectionToErpCommand
import com.idrsys.ailis.sales.application.dto.request.collection.UpdateClosingRequest
import com.idrsys.ailis.sales.application.dto.request.collection.UpdateCollectionCommand
import com.idrsys.ailis.sales.application.dto.response.CollectionBillDetailResponse
import com.idrsys.ailis.sales.application.dto.response.*
import com.idrsys.ailis.sales.application.usecase.collection.CollectionCommandUseCase
import com.idrsys.ailis.sales.application.usecase.collection.CollectionQueryUseCase
import com.idrsys.ailis.sales.domain.model.CollectionBill
import com.idrsys.reactive.excel.ReactiveExcelWriter
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.time.LocalDate

/**
 * Collection Controller
 *
 * REST API endpoints for collection management (수금 관리)
 */
@Tag(name = "Collection", description = "수금 관리 API")
@RestController
@RequestMapping("/api/collections")
class CollectionController(
    private val collectionCommandUseCase: CollectionCommandUseCase,
    private val collectionQueryUseCase: CollectionQueryUseCase,
    private val excelWriter: ReactiveExcelWriter
) {


    /**
     * Register payment (입금 등록)
     *
     * @param request RegisterCollectionCommand
     * @param auth Authenticated admin from JWT token
     * @return CollectionBillResponse
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    suspend fun registerPayment(
        @RequestBody request: RegisterCollectionCommand,
        @Parameter(hidden = true) @JwtAuthorization auth: AuthenticationAdmin
    ): CollectionBillResponse {
        return when {
            !request.bankDepositId.isNullOrBlank() && request.cardPayId.isNullOrBlank() -> {
                // 은행 입금만 있음
                collectionCommandUseCase.registerBankDeposit(request, auth.adminId)
            }
            !request.cardPayId.isNullOrBlank() && request.bankDepositId.isNullOrBlank() -> {
                // 카드 결제만 있음
                collectionCommandUseCase.registerCardPayment(request, auth.adminId)
            }
            request.bankDepositId.isNullOrBlank() && request.cardPayId.isNullOrBlank() -> {
                // 둘 다 없음 → 현금/어음
                collectionCommandUseCase.registerCashOrBillPayment(request, auth.adminId)
            }
            else -> {
                // 둘 다 있거나 예상치 못한 경우
                throw IllegalArgumentException(
                    "잘못된 요청입니다. bankDepositId: ${request.bankDepositId}, cardPayId: ${request.cardPayId}"
                )
            }
        }
    }
    @Operation(summary = "입금 수정", description = "입금 내용 수정")
    @PutMapping("/{colBillId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    suspend fun updatePayment(
        @PathVariable colBillId: String,
        @RequestBody request: UpdateCollectionCommand,
        @Parameter(hidden = true) @JwtAuthorization auth: AuthenticationAdmin,
    ): CollectionBillResponse {
        return when {
            !request.bankDepositId.isNullOrBlank() && request.cardPayId.isNullOrBlank() -> {
                // 은행 입금만 있음
                collectionCommandUseCase.updateBankDeposit(colBillId, request, auth.adminId)
            }
            !request.cardPayId.isNullOrBlank() && request.bankDepositId.isNullOrBlank() -> {
                // 카드 결제만 있음
                collectionCommandUseCase.updateCardPayment(colBillId, request, auth.adminId)
            }
            request.bankDepositId.isNullOrBlank() && request.cardPayId.isNullOrBlank() -> {
                // 둘 다 없음 → 현금/어음
                collectionCommandUseCase.updateCashOrBillPayment(colBillId, request, auth.adminId)
            }
            else -> {
                // 둘 다 있거나 예상치 못한 경우
                throw IllegalArgumentException(
                    "잘못된 요청입니다. bankDepositId: ${request.bankDepositId}, cardPayId: ${request.cardPayId}"
                )
            }
        }
    }

    @Operation(summary = "Find all collections", description = "입금 목록 조회")
    @GetMapping
    suspend fun getCollectionBills(
        @RequestParam startDt: LocalDate,
        @RequestParam endDt: LocalDate,
        @RequestParam custCd: String?,
        @RequestParam closingCd: String?,
        @RequestParam bzoffiCd: String?,

        ): Flow<CollectionBillListResponse> {
        val searchParam = CollectionListSearchParam(
            custCd = custCd,
            startDt = startDt,
            endDt = endDt,
            closingCd = closingCd,
            bzoffiCd = bzoffiCd
        )
        return collectionCommandUseCase.findCollectionBills(searchParam)
    }

    @Operation(summary = "입금내역 마감처리", description = "입금내역 마감/마감해제 ")
    @PutMapping("/closing/{colbillId}")
    suspend fun setColbillClosing(
        @PathVariable colbillId: String,
        @RequestBody request: UpdateClosingRequest,
        @Parameter(hidden = true) @JwtAuthorization auth: AuthenticationAdmin
    ): CollectionBillResponse {
        return collectionCommandUseCase.setColbillClosing(colbillId, request,auth.adminId)
    }
    /**
     * Delete collection bill (입금 삭제)
     *
     * @param colbillId Collection bill ID
     * @param auth Authenticated admin from JWT token
     * @return DeleteCollectionBillResponse
     */
    @Operation(summary = "입금 삭제", description = "입금 내역 삭제")
    @DeleteMapping("/{colbillId}")
    suspend fun deleteCollectionBill(
        @PathVariable colbillId: String,
        @Parameter(hidden = true) @JwtAuthorization auth: AuthenticationAdmin
    ): DeleteCollectionBillResponse {
        return collectionCommandUseCase.deleteCollectionBill(colbillId, auth.adminId)
    }

    /**
     * Register split payment (카드 분할 등록)
     *
     * @param request RegisterSplitPaymentCommand
     * @param auth Authenticated admin from JWT token
     * @return SplitCollectionResponse
     */
    @Operation(summary = "카드 분할 등록", description = "하나의 카드 입금을 여러 고객에게 분할 등록")
    @PostMapping("/card-payments/split")
    @ResponseStatus(HttpStatus.CREATED)
    suspend fun registerSplitCardPayment(
        @RequestBody request: RegisterSplitPaymentCommand,
        @Parameter(hidden = true) @JwtAuthorization auth: AuthenticationAdmin
    ): SplitCollectionResponse {
        return collectionCommandUseCase.registerSplitPayment(request, auth.adminId)
    }

    /**
     * Register split payment (은행 분할 등록)
     *
     * @param request RegisterSplitPaymentCommand
     * @param auth Authenticated admin from JWT token
     * @return SplitCollectionResponse
     */
    @Operation(summary = "은행 분할 등록", description = "하나의 은행 입금을 여러 고객에게 분할 등록")
    @PostMapping("/bank-deposits/split")
    @ResponseStatus(HttpStatus.CREATED)
    suspend fun registerSplitBankDeposit(
        @RequestBody request: RegisterSplitPaymentCommand,
        @Parameter(hidden = true) @JwtAuthorization auth: AuthenticationAdmin
    ): SplitCollectionResponse {
        return collectionCommandUseCase.registerSplitPayment(request, auth.adminId)
    }




    /**
     * Send collection to ERP (ERP 전송)
     *
     * @param request SendCollectionToErpCommand
     * @param auth Authenticated admin from JWT token
     * @return SendCollectionResponse
     */
    @Operation(summary = "ERP 전송 (SSE 스트림)", description = "선택한 입금 내역을 건별 ERP 전송, 진행상황을 SSE로 전달")
    @PostMapping("/send-to-erp", produces = [org.springframework.http.MediaType.TEXT_EVENT_STREAM_VALUE])
    fun sendCollectionToErp(
        @RequestBody request: SendCollectionToErpCommand,
        @Parameter(hidden = true) @JwtAuthorization auth: AuthenticationAdmin
    ): Flow<CollectionSendProgress> {
        return collectionCommandUseCase.sendCollectionToErpFlow(request, auth.adminId)
    }

    /**
     * Get collection ledger (거래내역 조회)
     *
     * @param custCd Customer code
     * @param startDt Start date
     * @param endDt End date
     * @return CollectionLedgerResponse
     */
    @Operation(summary = "거래내역 조회", description = "고객별 청구수금원장 조회 (청구 및 수금 거래내역)")
    @GetMapping("/ledger/{custCd}")
    suspend fun getCollectionLedger(
        @PathVariable custCd: String,
        @RequestParam(required = false) startDt: LocalDate?,
        @RequestParam(required = false) endDt: LocalDate?,
    ): CollectionLedgerResponse {
        return collectionQueryUseCase.getCollectionLedger(custCd, startDt, endDt)
    }

    @Operation(summary = "거래내역 엑셀 다운로드")
    @GetMapping("/ledger/{custCd}/excel")
    suspend fun downloadCollectionLedgerExcel(
        @PathVariable custCd: String,
        @RequestParam(required = false) startDt: LocalDate?,
        @RequestParam(required = false) endDt: LocalDate?,
    ): ResponseEntity<Flow<DataBuffer>> {
        val ledger = collectionQueryUseCase.getCollectionLedger(custCd, startDt, endDt)
        val txns = ledger.transactions
        val filteredDemandTotal = txns.fold(java.math.BigDecimal.ZERO) { acc, t -> acc + t.demandAmt }
        val filteredCollectTotal = txns.fold(java.math.BigDecimal.ZERO) { acc, t -> acc + t.collectAmt }
        val rows = txns.map { t ->
            CollectionLedgerExcelRow(
                colbillDt = t.colbillDt.toString(),
                custCd = t.custCd,
                custNm = t.custNm,
                isRprs = if (t.isRprs) "대표" else "부속",
                division = t.division,
                divisionType = if (t.advreceYn) "선수금" else "일반",
                colbillAmt = t.demandAmt,
                collectAmt = t.collectAmt,
                balance = t.balance,
                colbillItemNm = if (t.colbillItemNm == "청구") null else t.colbillItemNm,
            )
        } + CollectionLedgerExcelRow(
            colbillDt = "",
            custCd = "",
            custNm = null,
            isRprs = "",
            division = "합계",
            divisionType = "",
            colbillAmt = filteredDemandTotal,
            collectAmt = filteredCollectTotal,
            balance = null,
            colbillItemNm = null,
        )
        val filename = URLEncoder.encode("거래내역_${LocalDate.now()}.xlsx", StandardCharsets.UTF_8.toString())
        val excelFlow = excelWriter.generateExcel(rows, CollectionLedgerExcelRow::class, "거래내역")
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''$filename")
            .header(HttpHeaders.CONTENT_TYPE, "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
            .header("Access-Control-Expose-Headers", "Content-Disposition")
            .body(excelFlow)
    }

    /**
     * Get collection allocation (수금→청구 FIFO 가상 할당 조회)
     *
     * colbill detail 테이블 없이 쿼리 시점 FIFO 매칭으로 계산됨.
     * 대표/부속 통합발행 그룹을 단일 결과로 정산.
     *
     * @param custCd 거래처코드 (대표/부속 자동 해소)
     * @param startDt 청구 기준일 시작 (optional)
     * @param endDt   청구 기준일 종료 (optional)
     */
    @Operation(summary = "수금→청구 할당 조회", description = "청구 demand에 대한 수금 FIFO 가상 할당 결과 조회 (colbill detail 없이 쿼리 시점 계산)")
    @GetMapping("/allocation/{custCd}")
    suspend fun getCollectionAllocation(
        @PathVariable custCd: String,
        @RequestParam(required = false) startDt: LocalDate?,
        @RequestParam(required = false) endDt: LocalDate?
    ): CollectionAllocationResponse {
        return collectionQueryUseCase.getCollectionAllocation(custCd, startDt, endDt)
    }

    /**
     * Get per-customer detail breakdown for a colbill (수금상세 조회)
     *
     * Returns sbl_colbill_detail rows with custNm.
     * Used by both 입금목록 drill-down and 거래내역 수금행 drill-down.
     */
    @Operation(summary = "수금상세 조회", description = "수금 건의 거래처별 분배 내역 조회")
    @GetMapping("/{colbillId}/details")
    suspend fun getCollectionBillDetails(
        @PathVariable colbillId: String
    ): List<CollectionBillDetailResponse> {
        return collectionQueryUseCase.getCollectionBillDetails(colbillId)
    }

    /**
     * Get card payment list (카드 입금내역 조회)
     *
     * @param startDt Start date
     * @param endDt End date
     * @param payDivCd Payment division code (10: approved, 20: cancelled)
     * @param regYn Registration status
     * @return Flow of CardPaymentResponse
     */
    @Operation(summary = "카드 입금내역 조회", description = "신용카드 입금내역 조회 (VAN사로부터 수신한 데이터)")
    @GetMapping("/card-payments")
    suspend fun getCardPaymentList(
        @RequestParam startDt: String,
        @RequestParam endDt: String,
        @RequestParam(required = false) payDivCd: String?,
        @RequestParam(required = false) regYn: Boolean?
    ): Flow<CardPaymentResponse> {
        val searchParam = CardPaymentSearchParam(
            startDt = startDt,
            endDt = endDt,
            payDivCd = payDivCd,
            regYn = regYn
        )
        return collectionQueryUseCase.getCardPaymentList(searchParam)
    }

    /**
     * Get bank deposit list (은행 입금내역 조회)
     *
     * @param startDt Start date
     * @param endDt End date
     * @param regYn Registration status
     * @return Flow of BankDepositResponse
     */
    @Operation(summary = "은행 입금내역 조회", description = "은행계좌 입금내역 조회 (ERP로부터 수신한 가수금 데이터)")
    @GetMapping("/bank-deposits")
    suspend fun getBankDepositList(
        @RequestParam startDt: LocalDate,
        @RequestParam endDt: LocalDate,
        @RequestParam(required = false) regYn: Boolean?
    ): Flow<BankDepositResponse> {
        val searchParam = BankDepositSearchParam(
            startDt = startDt,
            endDt = endDt,
            regYn = regYn
        )
        return collectionQueryUseCase.getBankDepositList(searchParam)
    }

    /**
     * Get collection bills generated from a card payment (카드결제로 생성된 수금 목록 조회)
     *
     * @param cardPayId Card payment ID
     * @return Flow of CollectionBillListResponse
     */
    @Operation(summary = "카드결제 수금 목록 조회", description = "카드결제 ID로 생성된 수금(colbill) 목록 조회")
    @GetMapping("/card-payments/{cardPayId}/colbills")
    suspend fun getColbillsByCardPay(
        @PathVariable cardPayId: String
    ): Flow<CollectionBillListResponse> {
        return collectionQueryUseCase.getColbillsByCardPayId(cardPayId)
    }

    /**
     * Get collection bills generated from a bank deposit (은행입금으로 생성된 수금 목록 조회)
     *
     * @param bankDepositId Bank deposit ID
     * @return Flow of CollectionBillListResponse
     */
    @Operation(summary = "은행입금 수금 목록 조회", description = "은행입금 ID로 생성된 수금(colbill) 목록 조회")
    @GetMapping("/bank-deposits/{bankDepositId}/colbills")
    suspend fun getColbillsByBankDeposit(
        @PathVariable bankDepositId: String
    ): Flow<CollectionBillListResponse> {
        return collectionQueryUseCase.getColbillsByBankDepositId(bankDepositId)
    }
}
