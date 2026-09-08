package com.idrsys.ailis.sales.adapter.repository.billing

import com.idrsys.ailis.sales.adapter.persistence.mapper.toDemand
import com.idrsys.ailis.sales.adapter.persistence.mapper.toDemandMonthlyInfo
import com.idrsys.ailis.sales.adapter.persistence.mapper.toDemandWithCustInfo
import com.idrsys.ailis.sales.application.dto.query.DemandMonthlyInfo
import com.idrsys.ailis.sales.application.dto.query.DemandWithCustInfo
import com.idrsys.ailis.sales.application.dto.request.billing.AgingAnalysisSearchParam
import com.idrsys.ailis.sales.application.dto.request.billing.DemandSearchParam
import com.idrsys.ailis.sales.application.dto.response.AgingAnalysisResponse
import com.idrsys.ailis.sales.application.required.repository.billing.DemandRepository
import com.idrsys.ailis.sales.domain.model.Demand
import com.idrsys.ailis.sales.generated.jooq.Tables.SBL_COLLEDGER
import com.idrsys.ailis.sales.generated.jooq.Tables.SBL_DEMAND
import com.idrsys.ailis.sales.generated.jooq.Tables.SCS_CUST_MST
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.springframework.r2dbc.core.DatabaseClient
import org.springframework.stereotype.Repository
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

@Repository
class DemandRepositoryImpl(
    private val demandDataRepository: DemandDataRepository,
    private val dslContext: DSLContext,
    private val databaseClient: DatabaseClient
) : DemandRepository {

    // Basic CRUD operations (delegated to Spring Data R2DBC)
    override suspend fun save(demand: Demand): Demand {
        return demandDataRepository.save(demand)
    }

    override suspend fun findById(id: String): Demand? {
        return demandDataRepository.findById(id)
    }

    override suspend fun delete(demand: Demand) {
        demandDataRepository.delete(demand)
    }

    override suspend fun existsOverlappingDemand(
        custCd: String,
        startDt: LocalDate,
        endDt: LocalDate,
        demandType: String
    ): Boolean {
        val query = dslContext.selectOne()
            .from(SBL_DEMAND)
            .where(
                SBL_DEMAND.CUST_CD.eq(custCd),
                SBL_DEMAND.DEMAND_TYPE.eq(demandType),
                SBL_DEMAND.DEMAND_START_DT.le(endDt),
                SBL_DEMAND.DEMAND_END_DT.ge(startDt)
            )
            .limit(1)

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { _, _ -> true }.one().awaitSingleOrNull() ?: false
    }

    // Custom query operations (implemented with jOOQ)
    override fun findDemands(searchParam: DemandSearchParam): Flow<Demand> {
        val conditions = buildConditions(searchParam)
        val query = dslContext.select(SBL_DEMAND.asterisk())
            .from(SBL_DEMAND)
            .where(conditions)
            .orderBy(SBL_DEMAND.DEMAND_DT.desc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.toDemand() }.all().asFlow()
    }

    override fun findDemandsWithCustInfo(searchParam: DemandSearchParam): Flow<DemandWithCustInfo> {
        val conditions = buildConditions(searchParam)
        val query = dslContext.select(
            SBL_DEMAND.asterisk(),
            SCS_CUST_MST.CUST_NM,
            SCS_CUST_MST.BZOFFI_CD,
            SCS_CUST_MST.SAP_CUST_CD
        )
            .from(SBL_DEMAND)
            .leftJoin(SCS_CUST_MST).on(SBL_DEMAND.CUST_CD.eq(SCS_CUST_MST.CUST_CD))
            .where(conditions)
            .orderBy(SBL_DEMAND.DEMAND_DT.desc())

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.toDemandWithCustInfo() }.all().asFlow()
    }

    override suspend fun findDemandById(demandId: String): Demand? {
        val query = dslContext.select(SBL_DEMAND.asterisk())
            .from(SBL_DEMAND)
            .where(SBL_DEMAND.DEMAND_ID.eq(demandId))

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.toDemand() }.one().awaitSingleOrNull()
    }

    override suspend fun findModifiableByMonth(startDt: LocalDate, endDt: LocalDate): List<DemandMonthlyInfo> {
        val query = dslContext.select(
            SBL_DEMAND.DEMAND_ID,
            SBL_DEMAND.CUST_CD,
            SBL_DEMAND.DEMAND_TYPE,
            SBL_DEMAND.CURR_CD,
            SBL_DEMAND.STND_PRICE,
            SBL_DEMAND.SUPVAL,
            SBL_DEMAND.ADDTAX,
            SBL_DEMAND.DEMAND_CHARGE,
            SBL_DEMAND.COLLEDGER_ID
        )
            .from(SBL_DEMAND)
            .where(
                SBL_DEMAND.DEMAND_START_DT.eq(startDt),
                SBL_DEMAND.DEMAND_END_DT.eq(endDt),
                SBL_DEMAND.SLSTMT_NO.isNull
            )

        var sql = databaseClient.sql(query.sql)
        query.bindValues.forEachIndexed { i, v -> sql = sql.bind(i, v) }

        return sql.map { row, _ -> row.toDemandMonthlyInfo() }
            .all()
            .asFlow()
            .toList()
    }

    override suspend fun findAgingAnalysis(searchParam: AgingAnalysisSearchParam): List<AgingAnalysisResponse> {
        val startDt = searchParam.startMonth.atDay(1)
        val endDt = searchParam.endMonth.atEndOfMonth()

        // 대표거래처 코드 필드: COALESCE(rprs_cust_cd, cust_cd)
        val rprsCustCdField = DSL.coalesce(SCS_CUST_MST.RPRS_CUST_CD, SCS_CUST_MST.CUST_CD)
        val demandMonthField = DSL.field("TO_CHAR({0}, 'YYYY-MM')", String::class.java, SBL_DEMAND.DEMAND_DT)

        // 1. 월별 청구금액 (마감된 demand)
        val demandConditions = mutableListOf<Condition>()
        demandConditions += SBL_DEMAND.DEMAND_DT.between(startDt, endDt)
        demandConditions += SCS_CUST_MST.FRGN_ACCT_YN.eq(false) // 국내만
        searchParam.custCd?.takeIf { it.isNotBlank() }?.let {
            demandConditions += rprsCustCdField.eq(it)
        }

        val demandQuery = dslContext.select(
            rprsCustCdField.`as`("rprs_cust_cd"),
            demandMonthField.`as`("demand_month"),
            DSL.sum(SBL_DEMAND.DEMAND_CHARGE).`as`("monthly_demand")
        )
            .from(SBL_DEMAND)
            .join(SCS_CUST_MST).on(SBL_DEMAND.CUST_CD.eq(SCS_CUST_MST.CUST_CD))
            .where(demandConditions)
            .groupBy(rprsCustCdField, demandMonthField)

        var demandSql = databaseClient.sql(demandQuery.sql)
        demandQuery.bindValues.forEachIndexed { i, v -> demandSql = demandSql.bind(i, v) }

        data class MonthlyAmt(val rprsCustCd: String, val month: String, val amt: BigDecimal)

        val monthlyDemands = demandSql.map { row, _ ->
            MonthlyAmt(
                rprsCustCd = row.get("rprs_cust_cd", String::class.java)!!,
                month = row.get("demand_month", String::class.java)!!,
                amt = row.get("monthly_demand", BigDecimal::class.java) ?: BigDecimal.ZERO
            )
        }.all().asFlow().toList()

        // 2. 월별 수금금액 (colledger에서 수금 항목)
        val colledgerMonthField = DSL.field("TO_CHAR({0}, 'YYYY-MM')", String::class.java, SBL_COLLEDGER.COLBILL_DT)
        val colRprsCustCdField = DSL.coalesce(SCS_CUST_MST.RPRS_CUST_CD, SCS_CUST_MST.CUST_CD)

        val collectConditions = mutableListOf<Condition>()
        collectConditions += SBL_COLLEDGER.COLBILL_DT.between(startDt, endDt)
        collectConditions += SBL_COLLEDGER.COLBILL_DIV_CD.eq("1") // 수금
        collectConditions += SCS_CUST_MST.FRGN_ACCT_YN.eq(false)
        searchParam.custCd?.takeIf { it.isNotBlank() }?.let {
            collectConditions += colRprsCustCdField.eq(it)
        }

        val collectQuery = dslContext.select(
            colRprsCustCdField.`as`("rprs_cust_cd"),
            colledgerMonthField.`as`("collect_month"),
            DSL.sum(SBL_COLLEDGER.COLBILL_AMT).`as`("monthly_collect")
        )
            .from(SBL_COLLEDGER)
            .join(SCS_CUST_MST).on(SBL_COLLEDGER.CUST_CD.eq(SCS_CUST_MST.CUST_CD))
            .where(collectConditions)
            .groupBy(colRprsCustCdField, colledgerMonthField)

        var collectSql = databaseClient.sql(collectQuery.sql)
        collectQuery.bindValues.forEachIndexed { i, v -> collectSql = collectSql.bind(i, v) }

        val monthlyCollects = collectSql.map { row, _ ->
            MonthlyAmt(
                rprsCustCd = row.get("rprs_cust_cd", String::class.java)!!,
                month = row.get("collect_month", String::class.java)!!,
                amt = row.get("monthly_collect", BigDecimal::class.java) ?: BigDecimal.ZERO
            )
        }.all().asFlow().toList()

        // 3. 현재 미수금 (전체 기간 누적 청구 - 누적 수금)
        val balanceRprsCustCdField = DSL.coalesce(SCS_CUST_MST.RPRS_CUST_CD, SCS_CUST_MST.CUST_CD)
        val balanceConditions = mutableListOf<Condition>()
        balanceConditions += SCS_CUST_MST.FRGN_ACCT_YN.eq(false)
        searchParam.custCd?.takeIf { it.isNotBlank() }?.let {
            balanceConditions += balanceRprsCustCdField.eq(it)
        }

        // 누적 청구
        val totalDemandQuery = dslContext.select(
            balanceRprsCustCdField.`as`("rprs_cust_cd"),
            DSL.sum(SBL_DEMAND.DEMAND_CHARGE).`as`("total_demand")
        )
            .from(SBL_DEMAND)
            .join(SCS_CUST_MST).on(SBL_DEMAND.CUST_CD.eq(SCS_CUST_MST.CUST_CD))
            .where(balanceConditions)
            .groupBy(balanceRprsCustCdField)

        var totalDemandSql = databaseClient.sql(totalDemandQuery.sql)
        totalDemandQuery.bindValues.forEachIndexed { i, v -> totalDemandSql = totalDemandSql.bind(i, v) }

        val totalDemandMap = totalDemandSql.map { row, _ ->
            row.get("rprs_cust_cd", String::class.java)!! to
                    (row.get("total_demand", BigDecimal::class.java) ?: BigDecimal.ZERO)
        }.all().asFlow().toList().toMap()

        // 누적 수금
        val totalCollectConditions = mutableListOf<Condition>()
        totalCollectConditions += SBL_COLLEDGER.COLBILL_DIV_CD.eq("1")
        totalCollectConditions += SCS_CUST_MST.FRGN_ACCT_YN.eq(false)
        searchParam.custCd?.takeIf { it.isNotBlank() }?.let {
            totalCollectConditions += balanceRprsCustCdField.eq(it)
        }

        val totalCollectQuery = dslContext.select(
            balanceRprsCustCdField.`as`("rprs_cust_cd"),
            DSL.sum(SBL_COLLEDGER.COLBILL_AMT).`as`("total_collect")
        )
            .from(SBL_COLLEDGER)
            .join(SCS_CUST_MST).on(SBL_COLLEDGER.CUST_CD.eq(SCS_CUST_MST.CUST_CD))
            .where(totalCollectConditions)
            .groupBy(balanceRprsCustCdField)

        var totalCollectSql = databaseClient.sql(totalCollectQuery.sql)
        totalCollectQuery.bindValues.forEachIndexed { i, v -> totalCollectSql = totalCollectSql.bind(i, v) }

        val totalCollectMap = totalCollectSql.map { row, _ ->
            row.get("rprs_cust_cd", String::class.java)!! to
                    (row.get("total_collect", BigDecimal::class.java) ?: BigDecimal.ZERO)
        }.all().asFlow().toList().toMap()

        // 4. 대표거래처명 조회
        val allRprsCustCds = (monthlyDemands.map { it.rprsCustCd } +
                monthlyCollects.map { it.rprsCustCd } +
                totalDemandMap.keys + totalCollectMap.keys).toSet()

        if (allRprsCustCds.isEmpty()) return emptyList()

        val custNmQuery = dslContext.select(SCS_CUST_MST.CUST_CD, SCS_CUST_MST.CUST_NM)
            .from(SCS_CUST_MST)
            .where(SCS_CUST_MST.CUST_CD.`in`(allRprsCustCds))

        var custNmSql = databaseClient.sql(custNmQuery.sql)
        custNmQuery.bindValues.forEachIndexed { i, v -> custNmSql = custNmSql.bind(i, v) }

        val custNmMap = custNmSql.map { row, _ ->
            row.get("cust_cd", String::class.java)!! to
                    (row.get("cust_nm", String::class.java) ?: "")
        }.all().asFlow().toList().toMap()

        // 5. 결과 조합
        val monthCount = searchParam.startMonth.until(searchParam.endMonth, ChronoUnit.MONTHS) + 1L
        val demandsByRprs = monthlyDemands.groupBy { it.rprsCustCd }
        val collectsByRprs = monthlyCollects.groupBy { it.rprsCustCd }

        return allRprsCustCds.map { rprsCustCd ->
            val demands = demandsByRprs[rprsCustCd] ?: emptyList()
            val collects = collectsByRprs[rprsCustCd] ?: emptyList()

            val monthlyDemandMap = demands.associate { it.month to it.amt }
            val totalDemandInPeriod = demands.sumOf { it.amt }
            val totalCollectInPeriod = collects.sumOf { it.amt }
            val currentBalance = (totalDemandMap[rprsCustCd] ?: BigDecimal.ZERO) -
                    (totalCollectMap[rprsCustCd] ?: BigDecimal.ZERO)

            AgingAnalysisResponse(
                rprsCustCd = rprsCustCd,
                rprsCustNm = custNmMap[rprsCustCd] ?: "",
                monthlyDemands = monthlyDemandMap,
                avgDemandCharge = if (monthCount > 0) totalDemandInPeriod.divide(
                    BigDecimal(monthCount), 0, RoundingMode.HALF_UP
                ) else BigDecimal.ZERO,
                avgCollectAmt = if (monthCount > 0) totalCollectInPeriod.divide(
                    BigDecimal(monthCount), 0, RoundingMode.HALF_UP
                ) else BigDecimal.ZERO,
                currentBalance = currentBalance,
            )
        }
            .let { list ->
                if (searchParam.excludeZeroBalance) {
                    list.filter { it.currentBalance.compareTo(BigDecimal.ZERO) != 0 }
                } else list
            }
            .sortedBy { it.rprsCustCd }
    }

    private fun buildConditions(searchParam: DemandSearchParam): List<Condition> {
        val conds = mutableListOf<Condition>()

        // Date range filter
        conds += SBL_DEMAND.DEMAND_DT.between(searchParam.startDt, searchParam.endDt)

        // Customer code filter
        searchParam.custCd?.takeIf { it.isNotBlank() }?.let {
            conds += SBL_DEMAND.CUST_CD.eq(it)
        }

        searchParam.branchCd?.takeIf { it.isNotBlank() }?.let {
            conds += SCS_CUST_MST.BZOFFI_CD.eq(it)
        }

        // Foreign account filter (via SCS_CUST_MST join) - null means all (no filter)
        searchParam.frgnAcctYn?.let {
            conds += SCS_CUST_MST.FRGN_ACCT_YN.eq(it)
        }

        // Note: SETTLED demands are all records in SBL_DEMAND table
        // (SLSTMT_NO is only set after SAP transmission, not at billing close time)

        return conds
    }
}
