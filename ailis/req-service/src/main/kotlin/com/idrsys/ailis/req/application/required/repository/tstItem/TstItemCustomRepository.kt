package com.idrsys.ailis.req.application.required.repository.tstItem

import com.idrsys.ailis.req.application.dto.query.*
import com.idrsys.ailis.req.application.dto.request.tstItem.LimsApplyBulkCommand
import com.idrsys.ailis.req.application.dto.request.inner.BillingRequestDetail
import com.idrsys.ailis.req.application.dto.request.inner.BillingRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.ClosedDemandSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.UnbilledDemandSearchParam
import com.idrsys.ailis.req.application.dto.request.inner.UnbilledDemandSummary
import com.idrsys.ailis.req.application.dto.request.btsItem.BtsItemSearchParam
import com.idrsys.ailis.req.application.dto.request.linkInfo.ApiRequestSearchParam
import com.idrsys.ailis.req.application.dto.request.tstItem.ChargeMismatchSearchParam
import com.idrsys.ailis.req.application.dto.request.tstItem.ChargeRecalcItem
import com.idrsys.ailis.req.application.dto.request.tstItem.TstItemSearchParam
import com.idrsys.ailis.req.application.dto.response.BtsItemSimpleResponse
import com.idrsys.ailis.req.application.dto.response.TstItemStatusResponse
import com.idrsys.ailis.req.domain.model.TstItem
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Pageable
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

interface TstItemCustomRepository {
    // SELECT operations

    suspend fun findBtsItemSimpleList(searchParam: BtsItemSearchParam): List<BtsItemSimpleResponse>

    suspend fun findTstItemsByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): List<TstItemInfo>
    suspend fun findTstItemsByTstReqDtAndTstReqNoPairs(tstReqDtAndTstReqNoPairs: List<Pair<LocalDate, Long>>): List<TstItemInfo>
    suspend fun findTstItemsByIds(ids: List<String>): List<TstItemInfo>
    suspend fun countTstItems(searchParam: TstItemSearchParam): Long
    suspend fun findTstItems(searchParam: TstItemSearchParam, pageable: Pageable = Pageable.unpaged()): List<TstItemListInfo>

    // UPDATE operations
    suspend fun cancelByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long, worker: String, now: LocalDateTime): Int

    // DELETE operations
    suspend fun deleteByTstReqDtAndTstReqNo(tstReqDt: LocalDate, tstReqNo: Long): Int
    suspend fun deleteByTstReqDtAndTstReqNoAndTstCd(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): Int
    suspend fun deleteByTstReqDtAndTstReqNoAndTstCds(tstReqDt: LocalDate, tstReqNo: Long, tstCds: List<String>): Int

    // Charge enrichment
    suspend fun fetchAndApplyCharges(tstItems: List<TstItem>, custCd: String, tstReqDt: LocalDate)

    // TAT 정보 조회 (tst_req_dt 기준 유효한 bts_item 버전의 tatday/dayweek)
    suspend fun findTatInfoMap(tstCds: List<String>, tstReqDt: LocalDate): Map<String, TatInfo>

    // --- Unbilled Demand (Inner API) ---
    /**
     * Find unbilled demand summary grouped by customer
     *
     * Business Rules:
     * - Only includes test items with closingCd = "CLCD_N" (unbilled)
     * - Aggregates amounts per customer
     * - Counts number of test requests per customer
     */
    fun findUnbilledDemandSummary(
        searchParam: UnbilledDemandSearchParam
    ): Flow<UnbilledDemandSummary>

    /**
     * Find closed demand summary grouped by customer (CLCD_Y items)
     *
     * Business Rules:
     * - Only includes test items with closingCd = "CLCD_Y" (already closed)
     * - Aggregates amounts per customer for re-aggregation by billing key
     */
    fun findClosedDemandSummary(
        searchParam: ClosedDemandSearchParam
    ): Flow<UnbilledDemandSummary>

    // --- Billing Request (Inner API) ---
    /**
     * Find billing request details (non-aggregated)
     *
     * Business Rules:
     * - Returns individual test item records (no GROUP BY)
     * - Joins rbs_tst_item, rbs_patient, bts_item tables
     * - Filters by directAcctCd and date range
     * - Optionally filters by closingCd
     */
    fun findBillingRequests(
        searchParam: BillingRequestSearchParam
    ): Flow<BillingRequestDetail>

    suspend fun countBillingRequests(
        searchParam: BillingRequestSearchParam
    ): Long

    suspend fun findBillingRequestsList(
        searchParam: BillingRequestSearchParam,
        pageable: Pageable
    ): List<BillingRequestDetail>

    // --- TstItem Closing (Inner API) ---
    /**
     * Bulk update closing information for test items
     *
     * Business Rules:
     * - Only updates test items with closingCd = "CLCD_N" (unbilled)
     * - Sets closingCd = "CLCD_Y", closing_dtime, closing_supval, closing_addtax, etc.
     * - Filters by custCd list (via RBS_PATIENT.CUST_CD) and date range
     */
    suspend fun bulkUpdateClosingInfo(
        custCds: List<String>,
        startDt: LocalDate,
        endDt: LocalDate,
        exrtId: Long?,
        stndExrt: BigDecimal?,
        closingMemo: String?,
        closingUser: String,
        tstReqDivCd: String? = null,
        crcyCd: String? = null,
    ): Int

    /**
     * Find test items that were just closed in the current batch operation
     *
     * Business Rules:
     * - Selects items with closingCd = "CLCD_Y", matching closingUser and closingDtime >= since
     * - Used to create tst_item_hst records after bulkUpdateClosingInfo
     */
    suspend fun findRecentlyClosedItems(
        custCds: List<String>,
        startDt: LocalDate,
        endDt: LocalDate,
        closingUser: String,
        since: LocalDateTime
    ): List<TstItemInfo>

    /**
     * Bulk release closing information for test items
     *
     * Business Rules:
     * - Only releases test items with closingCd = "CLCD_Y" (billed)
     * - Sets closingCd = "CLCD_N", clears closing_dtime and closing fields
     * - Filters by custCd list (via RBS_PATIENT.CUST_CD) and date range
     */
    suspend fun bulkReleaseClosingInfo(
        custCds: List<String>,
        startDt: LocalDate,
        endDt: LocalDate,
        updater: String,
        tstReqDivCd: String? = null,
        crcyCd: String? = null,
    ): Int

    /**
     * Find test items that were just released in the current batch operation
     *
     * Business Rules:
     * - Selects items with closingCd = "CLCD_N", matching updater and updateDtime >= since
     * - Used to create tst_item_hst records after bulkReleaseClosingInfo
     */
    suspend fun findRecentlyReleasedItems(
        custCds: List<String>,
        startDt: LocalDate,
        endDt: LocalDate,
        updater: String,
        since: LocalDateTime
    ): List<TstItemInfo>

    /**
     * 시검 승인 완료 시 rbs_tst_item 업데이트
     * - tst_req_div_cd = 'RQDV_NC' (시검)
     * - demand_charge, supval, addtax 업데이트
     * - demand_price_update_yn = true
     */
    suspend fun updateForExamTestApproval(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        demandCharge: BigDecimal,
        supval: BigDecimal,
        addtax: BigDecimal,
        updater: String
    ): Int

    /**
     * 취소 승인 완료 시 rbs_tst_item 업데이트
     * - tst_req_stat_cd = 'RQST_C' (취소)
     * - demand_charge, supval, addtax 업데이트
     * - demand_price_update_yn = true
     */
    suspend fun updateForCancelApproval(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        demandCharge: BigDecimal,
        supval: BigDecimal,
        addtax: BigDecimal,
        updater: String
    ): Int

    // --- LIMS 상태 조회/변경 (Inner API) ---
    suspend fun findTstItemStatusByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): TstItemStatusResponse?

    suspend fun updateTstItemStatusByKey(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        statusCd: String,
        updater: String
    ): Int

    suspend fun updateTstItemTatByKey(
        tstReqDt: LocalDate,
        tstReqNo: Long,
        tstCd: String,
        tat: LocalDate,
        updater: String
    ): Int

    suspend fun findTstItemByKey(tstReqDt: LocalDate, tstReqNo: Long, tstCd: String): TstItemInfo?

    // --- LIMS 배치 전송 (Inner API for data-coll-service) ---
    /**
     * LIMS 미전송 검사항목 조회 (lims_apply_cd = 'LACD_DRAFT')
     * rbs_tst_item + rbs_patient + bts_item + bbs_spcm JOIN
     * ref_items: rbs_ref_item 코릴레이트 서브쿼리로 JSON 집계
     */
    fun findLimsDraftItems(tstReqDt: LocalDate? = null): Flow<LimsDraftItemInfo>

    /**
     * LIMS 재전송 대상 검사항목 조회 (tstItemId 목록 기준)
     * findLimsDraftItems()와 동일 JOIN 구조, lims_apply_cd 조건 없음
     */
    fun findLimsDraftItemsByIds(tstItemIds: List<String>): Flow<LimsDraftItemInfo>

    /**
     * LIMS 적용 코드 벌크 업데이트
     * lims_apply_cd 및 lims_apply_dtime 갱신
     */
    suspend fun bulkUpdateLimsApplyCd(command: LimsApplyBulkCommand, updater: String): Int

    // --- ExternalRequest 조회용 (rbs_tst_item + rbs_patient + bts_item JOIN) ---
    suspend fun findWithPatientByTstCdAndTstReqNo(custCd: String, tstCd: String, tstReqDt: LocalDate, tstReqNo: Long): TstItemWithPatientInfo?
    suspend fun findWithPatientByCustCdAndTstCdAndTstReqNo(custCd: String, tstCd: String, tstReqDt: LocalDate, tstReqNo: Long): TstItemListInfo?
    suspend fun findWithPatientByApiSearchParam(searchParam: ApiRequestSearchParam): List<TstItemWithPatientInfo>

    /**
     * 재검 처리: tst_req_stat_cd = 'RQST_R', retst_num + 1
     * - RQST_C(취소), CLCD_Y(청구마감) 항목은 호출 전 분리 후 전달
     */
    suspend fun bulkUpdateRetstStatus(tstItemIds: List<String>, updater: String): Int

    suspend fun findTstItemById(tstItemId: String): TstItemInfo?

    /**
     * 마감메모 단건 수정
     * - 마감 상태에 관계없이 수정 가능
     */
    suspend fun updateClosingMemoByTstItemId(tstItemId: String, closingMemo: String?, updater: String): Int

    /**
     * 의뢰의 전체 아이템 lims_apply_cd 일괄 변경 (amend confirm 후 LIMS 재전송 트리거)
     */
    suspend fun bulkUpdateLimsApplyCd(tstReqDt: java.time.LocalDate, tstReqNo: Long, limsApplyCd: String, updater: String): Int

    /**
     * 특정 환율ID를 참조하는 검사항목 건수 조회
     */
    suspend fun countByExrtId(exrtId: Long): Int

    /**
     * 수가 불일치 의뢰 건수 조회
     * 마감 전 + 취소 아닌 건 + 수동 변경 아닌 건 중 demand_charge가 currentCharge와 다른 건수
     */
    suspend fun countChargeMismatchItems(
        custCd: String,
        tstCd: String,
        startDt: LocalDate,
        endDt: LocalDate,
        currentCharge: BigDecimal
    ): Int

    /**
     * 수가 재계산 후보 항목 조회
     * 마감 전 + 취소 아닌 건 + 수동 변경 아닌 건 목록
     */
    suspend fun findChargeMismatchCandidates(
        searchParam: ChargeMismatchSearchParam
    ): List<ChargeMismatchCandidateInfo>

    /**
     * 수가 재계산 일괄 갱신
     */
    suspend fun bulkUpdateDemandCharges(
        items: List<ChargeRecalcItem>,
        updater: String
    ): Int
}
