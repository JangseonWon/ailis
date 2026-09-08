package com.idrsys.ailis.sales.application.required.external

import com.idrsys.ailis.sales.application.dto.response.inner.ReqServiceBillingRequestDetail
import com.idrsys.ailis.sales.application.dto.response.inner.ReqServiceBillingRequestPageResponse
import com.idrsys.ailis.sales.application.dto.response.inner.ReqServiceUnbilledDemandSummary
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.LocalDate

/**
 * req-service Inner API 클라이언트 인터페이스
 *
 * Clean Architecture의 Required Port로서 외부 서비스 호출을 추상화합니다.
 */
interface ReqServicePort {

    /**
     * Get unbilled demand summary from req-service
     *
     * @param startDt Start date
     * @param endDt End date
     * @param custCds Customer codes to filter by (optional, null means all)
     * @return List of unbilled demand summaries
     */
    suspend fun getUnbilledDemandSummary(
        startDt: LocalDate,
        endDt: LocalDate,
        custCds: List<String>? = null,
    ): List<ReqServiceUnbilledDemandSummary>

    /**
     * Get closed (CLCD_Y) demand summary from req-service for billing recalculation
     *
     * @param startDt Start date
     * @param endDt End date
     * @param custCds Customer codes to filter by (optional, null means all)
     * @return List of closed demand summaries per custCd
     */
    suspend fun getClosedDemandSummary(
        startDt: LocalDate,
        endDt: LocalDate,
        custCds: List<String>? = null,
    ): List<ReqServiceUnbilledDemandSummary>

    /**
     * Get billing request details from req-service
     *
     * @param startDt Start date
     * @param endDt End date
     * @param custCds Customer codes (representative + constituent accounts)
     * @param closingCd Closing code (optional)
     * @return Flow of billing request details
     */
    fun getBillingRequests(
        startDt: LocalDate,
        endDt: LocalDate,
        custCds: List<String>,
        closingCd: String? = null,
        tstReqDivCd: String? = null,
        crcyCd: String? = null,
        includeCancelled: Boolean = false,
    ): Flow<ReqServiceBillingRequestDetail>

    suspend fun getBillingRequestsPage(
        startDt: LocalDate,
        endDt: LocalDate,
        custCds: List<String>,
        closingCd: String? = null,
        tstReqDivCd: String? = null,
        crcyCd: String? = null,
        page: Int = 0,
        size: Int = 20,
    ): ReqServiceBillingRequestPageResponse

    /**
     * Update test item closing information
     *
     * @param directAcctCd Direct account code (= custCd)
     * @param startDt Start date
     * @param endDt End date
     * @param closingSupval Closing supply value
     * @param closingAddtax Closing additional tax
     * @param closingDemandCharge Closing demand charge
     * @param exrtId Exchange rate ID (optional)
     * @param closingMemo Closing memo (optional)
     * @param closingUser Closing user
     * @return Number of updated test items
     */
    suspend fun updateTstItemClosingInfo(
        custCds: List<String>,
        startDt: LocalDate,
        endDt: LocalDate,
        exrtId: Long? = null,
        stndExrt: BigDecimal? = null,
        closingMemo: String?,
        closingUser: String,
        tstReqDivCd: String? = null,
        crcyCd: String? = null,
    ): Int

    /**
     * Release test item closing information
     *
     * @param directAcctCd Direct account code (= custCd)
     * @param startDt Start date
     * @param endDt End date
     * @param updater Updater
     * @return Number of released test items
     */
    suspend fun releaseTstItemClosingInfo(
        custCds: List<String>,
        startDt: LocalDate,
        endDt: LocalDate,
        updater: String,
        tstReqDivCd: String? = null,
        crcyCd: String? = null,
    ): Int

    /**
     * 의뢰 검색
     * @param param 검색 조건
     * @return 의뢰 목록
     */
    suspend fun checkRequestsByCustCd(custCd: String): Int

    /**
     * 특정 환율ID를 참조하는 검사항목 건수 조회
     */
    suspend fun countTstItemsByExrtId(exrtId: Long): Int
}
