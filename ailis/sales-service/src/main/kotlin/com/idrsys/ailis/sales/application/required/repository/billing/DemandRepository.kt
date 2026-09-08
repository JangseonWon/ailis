package com.idrsys.ailis.sales.application.required.repository.billing

import com.idrsys.ailis.sales.application.dto.query.DemandMonthlyInfo
import com.idrsys.ailis.sales.application.dto.query.DemandWithCustInfo
import com.idrsys.ailis.sales.application.dto.request.billing.AgingAnalysisSearchParam
import com.idrsys.ailis.sales.application.dto.request.billing.DemandSearchParam
import com.idrsys.ailis.sales.application.dto.response.AgingAnalysisResponse
import com.idrsys.ailis.sales.domain.model.Demand
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Demand Repository (Port Interface)
 *
 * Combines basic CRUD operations and complex queries
 */
interface DemandRepository {
    // Basic CRUD operations
    suspend fun save(demand: Demand): Demand
    suspend fun findById(id: String): Demand?
    suspend fun delete(demand: Demand)
    suspend fun existsOverlappingDemand(
        custCd: String,
        startDt: LocalDate,
        endDt: LocalDate,
        demandType: String
    ): Boolean

    // Custom query operations
    /**
     * Find demands (settled)
     */
    fun findDemands(searchParam: DemandSearchParam): Flow<Demand>

    /**
     * Find demands with customer info (JOIN with scs_cust_mst)
     */
    fun findDemandsWithCustInfo(searchParam: DemandSearchParam): Flow<DemandWithCustInfo>

    /**
     * Find demand by ID
     */
    suspend fun findDemandById(demandId: String): Demand?

    /**
     * Find modifiable demands for a billing period (slstmt_no IS NULL)
     * Used for billing recalculation delta computation
     */
    suspend fun findModifiableByMonth(startDt: LocalDate, endDt: LocalDate): List<DemandMonthlyInfo>

    /**
     * 채권연령 분석 — 대표거래처별 월별 청구/수금/미수금 집계
     */
    suspend fun findAgingAnalysis(searchParam: AgingAnalysisSearchParam): List<AgingAnalysisResponse>
}
