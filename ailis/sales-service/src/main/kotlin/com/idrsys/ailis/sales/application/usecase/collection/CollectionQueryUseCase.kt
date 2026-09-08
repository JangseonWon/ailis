package com.idrsys.ailis.sales.application.usecase.collection

import com.idrsys.ailis.sales.application.dto.request.collection.BankDepositSearchParam
import com.idrsys.ailis.sales.application.dto.request.collection.CardPaymentSearchParam
import com.idrsys.ailis.sales.application.dto.response.BankDepositResponse
import com.idrsys.ailis.sales.application.dto.response.CardPaymentResponse
import com.idrsys.ailis.sales.application.dto.response.CollectionAllocationResponse
import com.idrsys.ailis.sales.application.dto.response.CollectionBillDetailResponse
import com.idrsys.ailis.sales.application.dto.response.CollectionBillListResponse
import com.idrsys.ailis.sales.application.dto.response.CollectionLedgerResponse
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Collection Query Use Case
 *
 * Handles read operations for collection domain
 */
interface CollectionQueryUseCase {
    /**
     * Get collection ledger for customer
     */
    suspend fun getCollectionLedger(custCd: String, startDt: LocalDate?, endDt: LocalDate?): CollectionLedgerResponse

    /**
     * Get card payment list (unregistered or all)
     */
    fun getCardPaymentList(searchParam: CardPaymentSearchParam): Flow<CardPaymentResponse>

    /**
     * Get bank deposit list (unregistered or all)
     */
    suspend fun getBankDepositList(searchParam: BankDepositSearchParam): Flow<BankDepositResponse>

    /**
     * Get collection bills generated from a card payment
     */
    suspend fun getColbillsByCardPayId(cardPayId: String): Flow<CollectionBillListResponse>

    /**
     * Get collection bills generated from a bank deposit
     */
    suspend fun getColbillsByBankDepositId(bankDepositId: String): Flow<CollectionBillListResponse>

    /**
     * Get collection allocation (수금→청구 FIFO 가상 할당, 조회 전용)
     *
     * colbill detail 테이블 없이 쿼리 시점 계산됨.
     * @param custCd 거래처코드 (대표/부속 자동 해소)
     * @param startDt 청구 기준일 시작 (null이면 전체)
     * @param endDt   청구 기준일 종료 (null이면 오늘까지)
     */
    suspend fun getCollectionAllocation(
        custCd: String,
        startDt: LocalDate?,
        endDt: LocalDate?
    ): CollectionAllocationResponse

    /**
     * Get per-customer detail breakdown for a single colbill (수금상세 조회).
     *
     * Returns the rows from sbl_colbill_detail joined with cust_mst for custNm,
     * with isRprs flag indicating whether each custCd is the 대표 of the billing group.
     * Used by both the 입금목록 drill-down and the 거래내역 drill-down.
     */
    suspend fun getCollectionBillDetails(colbillId: String): List<CollectionBillDetailResponse>
}
