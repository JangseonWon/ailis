package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.inner.BillingRequestDetail
import com.idrsys.ailis.req.application.dto.request.inner.BillingRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.TstItemClosingRequest
import com.idrsys.ailis.req.application.dto.request.inner.TstItemClosingReleaseRequest
import com.idrsys.ailis.req.application.dto.request.inner.TstItemClosingReleaseResponse
import com.idrsys.ailis.req.application.dto.request.inner.TstItemClosingResponse
import com.idrsys.ailis.req.application.dto.request.inner.ClosedDemandSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.UnbilledDemandSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.UnbilledDemandSummary
import com.idrsys.ailis.req.application.dto.query.LimsDraftItemInfo
import com.idrsys.ailis.req.application.dto.request.tstItem.LimsApplyBulkCommand
import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemDeleteCommand
import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemRetstCommand
import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemSearchParam
import com.idrsys.ailis.req.application.dto.request.tstItem.UpdateTstItemClosingMemoCommand
import com.idrsys.ailis.req.application.dto.response.TestRequestExcelResponse
import com.idrsys.ailis.req.application.dto.response.TstItemListResponse
import com.idrsys.ailis.req.application.dto.response.TstItemResponse
import com.idrsys.ailis.req.application.dto.response.TstItemRetstResponse
import com.idrsys.ailis.req.application.dto.response.TstItemStatusResponse
import com.idrsys.ailis.req.application.dto.response.UpdateTstItemClosingMemoResponse
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.time.LocalDate

interface TstItemUseCase {
    suspend fun getTstItemPage(searchParam: TstItemSearchParam, pageable: Pageable): Page<TstItemListResponse>

    suspend fun getTstItemExcelList(searchParam: TstItemSearchParam): List<TestRequestExcelResponse>

    suspend fun getTstItemsByPatient(tstReqDt: LocalDate, tstReqNo: Long): List<TstItemResponse>

    suspend fun deleteTstItemsAndSpcmsByTstReqDtAndTstReqNoAndTstCds(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        command: TstItemDeleteCommand,
        worker: String
    )

    // --- Unbilled Demand (Inner API) ---
    /**
     * Get unbilled demand summary (Inner API for sales-service)
     *
     * Business Rules:
     * - Only includes test items with closingCd = "CLCD_N" (unbilled)
     * - Aggregates amounts per customer
     * - Counts number of test requests per customer
     */
    fun getUnbilledDemandSummary(
        searchParam: UnbilledDemandSearchParam
    ): Flow<UnbilledDemandSummary>

    /**
     * Get closed demand summary (Inner API for sales-service billing recalculation)
     *
     * Business Rules:
     * - Only includes test items with closingCd = "CLCD_Y" (already closed)
     * - Aggregates amounts per custCd for re-mapping by rprsAcctBillCombPublYn
     */
    fun getClosedDemandSummary(
        searchParam: ClosedDemandSearchParam
    ): Flow<UnbilledDemandSummary>

    // --- Billing Request (Inner API) ---
    /**
     * Get billing request details (Inner API for sales-service)
     *
     * Business Rules:
     * - Returns individual test item records (non-aggregated)
     * - Filters by directAcctCd and date range
     * - Optionally filters by closingCd
     */
    fun getBillingRequests(
        searchParam: BillingRequestSearchParam
    ): Flow<BillingRequestDetail>

    suspend fun getBillingRequestsPage(
        searchParam: BillingRequestSearchParam,
        pageable: Pageable
    ): Page<BillingRequestDetail>

    // --- TstItem Closing (Inner API) ---
    /**
     * Update closing information for test items (Inner API for sales-service)
     *
     * Business Rules:
     * - Only updates test items with closingCd = "CLCD_N" (unbilled)
     * - Sets closingCd = "CLCD_Y" and closing-related fields
     * - Called when demand is created
     */
    suspend fun updateClosingInfo(
        request: TstItemClosingRequest,
        closingUser: String
    ): TstItemClosingResponse

    /**
     * Release closing information for test items (Inner API for sales-service)
     *
     * Business Rules:
     * - Only releases test items with closingCd = "CLCD_Y" (billed)
     * - Sets closingCd = "CLCD_N" and clears closing-related fields
     * - Called when demand is cancelled
     */
    suspend fun releaseClosingInfo(
        request: TstItemClosingReleaseRequest,
        updater: String
    ): TstItemClosingReleaseResponse

    // --- LIMS 상태 조회/변경 (Inner API) ---
    suspend fun getTstItemStatus(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): TstItemStatusResponse?

    suspend fun updateTstItemStatus(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String, statusCd: String, updater: String)

    suspend fun updateTstItemTat(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String, tat: LocalDate, updater: String)

    // --- LIMS 배치 전송 (Inner API for data-coll-service) ---
    /**
     * LIMS 미전송(LACD_DRAFT) 검사항목 조회
     * rbs_tst_item + rbs_patient + bts_item + bbs_spcm + rbs_ref_item(서브쿼리) JOIN
     */
    fun getLimsDraftItems(tstReqDt: LocalDate? = null): Flow<LimsDraftItemInfo>

    /**
     * LIMS 재전송 대상 검사항목 조회 (tstItemId 목록 기준)
     */
    fun getLimsDraftItemsByIds(tstItemIds: List<String>): Flow<LimsDraftItemInfo>

    /**
     * LIMS 적용 코드 벌크 업데이트 (LACD_SEND / LACD_FAIL)
     */
    suspend fun bulkUpdateLimsApplyCd(command: LimsApplyBulkCommand, updater: String): Int

    /**
     * 재검 처리 (tst_req_stat_cd → RQST_R, retst_num + 1)
     * - RQST_C(취소), CLCD_Y(청구마감) 항목은 skip → skippedTstCds 반환
     */
    suspend fun bulkUpdateRetstStatus(command: TstItemRetstCommand, worker: String): TstItemRetstResponse

    /**
     * 마감메모 수정 (마감 상태에 관계없이 수정 가능)
     */
    suspend fun updateClosingMemo(tstItemId: String, command: UpdateTstItemClosingMemoCommand, updater: String): UpdateTstItemClosingMemoResponse

    /**
     * 특정 환율ID를 참조하는 검사항목 건수 조회
     */
    suspend fun countTstItemsByExrtId(exrtId: Long): Int

    /**
     * 수가 불일치 의뢰 건수 조회
     */
    suspend fun countChargeMismatchItems(
        custCd: String,
        tstCd: String,
        startDt: LocalDate,
        endDt: LocalDate,
        currentCharge: java.math.BigDecimal
    ): Int

    /**
     * 수가 불일치 의뢰 항목 목록 조회 (sales-service 연동)
     */
    suspend fun getChargeMismatchItems(
        searchParam: com.idrsys.ailis.req.application.dto.request.tstItem.ChargeMismatchSearchParam
    ): List<com.idrsys.ailis.req.application.dto.response.ChargeMismatchResponse>

    /**
     * 수가 재계산 일괄 갱신
     */
    suspend fun recalcDemandCharges(
        command: com.idrsys.ailis.req.application.dto.request.tstItem.ChargeRecalcCommand,
        updater: String
    ): Int
}
