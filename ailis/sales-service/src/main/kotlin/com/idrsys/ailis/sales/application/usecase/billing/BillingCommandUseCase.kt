package com.idrsys.ailis.sales.application.usecase.billing

import com.idrsys.ailis.sales.application.dto.request.billing.CreateDemandCommand
import com.idrsys.ailis.sales.application.dto.request.billing.RecalculateBillingCommand
import com.idrsys.ailis.sales.application.dto.request.billing.SendSalesStatementBatchCommand
import com.idrsys.ailis.sales.application.dto.request.billing.UpdateDemandMemoCommand
import com.idrsys.ailis.sales.application.dto.response.CancelDemandResponse
import com.idrsys.ailis.sales.application.dto.response.CreateDemandResponse
import com.idrsys.ailis.sales.application.dto.response.RecalculateBillingResponse
import com.idrsys.ailis.sales.application.dto.response.SalesSlipProgress
import com.idrsys.ailis.sales.application.dto.response.SendSalesStatementBatchResponse
import com.idrsys.ailis.sales.application.dto.response.UpdateDemandMemoResponse
import kotlinx.coroutines.flow.Flow

/**
 * Billing Command Use Case
 *
 * Handles write operations for billing domain
 */
interface BillingCommandUseCase {
    /**
     * Create demand (청구서 생성 마감)
     */
    suspend fun createDemand(command: CreateDemandCommand, adminId: String): CreateDemandResponse

    /**
     * Cancel demand (청구서 취소)
     */
    suspend fun cancelDemand(demandId: String, adminId: String): CancelDemandResponse

    /**
     * Send sales statements to ERP in batch (매출전표 배치 생성) — SSE 스트림
     */
    fun sendSalesStatementBatchFlow(command: SendSalesStatementBatchCommand, adminId: String): Flow<SalesSlipProgress>

    /**
     * Recalculate billing demands (청구수가 재마감)
     * Recomputes sbl_demand based on current CLCD_Y tst-items and rprsAcctBillCombPublYn.
     * Does not touch tst-item closing state.
     */
    suspend fun recalculateBillingDemands(command: RecalculateBillingCommand, adminId: String): RecalculateBillingResponse

    /**
     * Update demand memo (청구 메모 수정)
     */
    suspend fun updateDemandMemo(demandId: String, command: UpdateDemandMemoCommand, adminId: String): UpdateDemandMemoResponse
}
