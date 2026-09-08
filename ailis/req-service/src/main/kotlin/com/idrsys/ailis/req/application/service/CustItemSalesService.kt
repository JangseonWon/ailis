package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.query.CustItemSalesInfo
import com.idrsys.ailis.req.application.dto.request.custItemSales.CustItemSalesSearchParam
import com.idrsys.ailis.req.application.dto.request.custItemSales.FilterCondition
import com.idrsys.ailis.req.application.dto.response.CustItemSalesExcelResponse
import com.idrsys.ailis.req.application.dto.response.CustItemSalesResponse
import com.idrsys.ailis.req.application.required.external.BaseServicePort
import com.idrsys.ailis.req.application.required.external.SalesServicePort
import com.idrsys.ailis.req.application.required.repository.custItemSales.CustItemSalesCustomRepository
import com.idrsys.ailis.req.application.usecase.CustItemSalesUseCase
import com.idrsys.ailis.req.generated.jooq.tables.BtsItem.BTS_ITEM
import com.idrsys.ailis.req.generated.jooq.tables.RbsPatient.RBS_PATIENT
import com.idrsys.ailis.req.generated.jooq.tables.RbsTstItem.RBS_TST_ITEM
import com.idrsys.ailis.req.generated.jooq.tables.RupApiReqStg.RUP_API_REQ_STG
import com.idrsys.ailis.req.generated.jooq.tables.TbsTstReport.TBS_TST_REPORT
import com.idrsys.reactive.excel.ReactiveExcelWriter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import org.springframework.core.io.buffer.DataBuffer
import org.jooq.Condition
import org.jooq.Field
import org.jooq.SortField
import org.jooq.impl.DSL
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Service
class CustItemSalesService(
    private val custItemSalesCustomRepository: CustItemSalesCustomRepository,
    private val salesServicePort: SalesServicePort,
    private val baseServicePort: BaseServicePort,
    private val excelWriter: ReactiveExcelWriter,
) : CustItemSalesUseCase {

    companion object {
        private val sortFieldMap: Map<String, Field<*>> = mapOf(
            "tstReqDt" to RBS_TST_ITEM.TST_REQ_DT,
            "tstReqNo" to RBS_TST_ITEM.TST_REQ_NO,
            "tstCd" to RBS_TST_ITEM.TST_CD,
            "tstNm" to BTS_ITEM.TST_NM,
            "tstLargeCateCd" to BTS_ITEM.TST_LARGE_CATE_CD,
            "tstMediumCateCd" to BTS_ITEM.TST_MEDIUM_CATE_CD,
            "insuApplyCd" to BTS_ITEM.INSU_APPLY_CD,
            "demandCharge" to RBS_TST_ITEM.DEMAND_CHARGE,
            "supval" to RBS_TST_ITEM.SUPVAL,
            "addtax" to RBS_TST_ITEM.ADDTAX,
            "custCd" to RBS_PATIENT.CUST_CD,
            "patNm" to RBS_PATIENT.PAT_NM,
            "tstReqDivCd" to RBS_TST_ITEM.TST_REQ_DIV_CD,
            "limsTatDt" to RBS_TST_ITEM.LIMS_TAT_DT,
            "limsRcvDtime" to TBS_TST_REPORT.LIMS_RCV_DTIME,
            "rstShort" to TBS_TST_REPORT.RST_SHORT,
            "reqCanYn" to RUP_API_REQ_STG.REQ_CAN_YN,
        )

        private val DATE_FORMATTER: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
        private val DATETIME_FORMATTER: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    }

    override suspend fun searchCustItemSales(
        searchParam: CustItemSalesSearchParam,
        pageable: Pageable,
    ): Page<CustItemSalesResponse> {
        val conditions = buildConditions(searchParam)
        val total = custItemSalesCustomRepository.countCustItemSales(conditions)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        val sortFields = buildSortFields(pageable.sort)
        val items = custItemSalesCustomRepository.findCustItemSales(conditions, pageable, sortFields)
        val enriched = enrich(items)
        return PageImpl(enriched.map { it.toResponse() }, pageable, total)
    }

    override fun downloadExcel(searchParam: CustItemSalesSearchParam): Flow<DataBuffer> {
        return flow {
            val conditions = buildConditions(searchParam)
            val items = custItemSalesCustomRepository.findCustItemSales(conditions, Pageable.unpaged(), emptyList())
            val enriched = enrich(items)
            emitAll(excelWriter.generateExcel(enriched.map { it.toExcelResponse() }, CustItemSalesExcelResponse::class, "거래처별품목별매출"))
        }
    }

    // ===== 조건 빌드 =====

    private suspend fun buildConditions(searchParam: CustItemSalesSearchParam): List<Condition> {
        val conditions = mutableListOf<Condition>()

        val custNmFilters = searchParam.filters.filter { it.field == "custNm" }
        val dbFilters = searchParam.filters.filter { sortFieldMap.containsKey(it.field) }

        // custNm 필터: sales-service에서 custCd 목록 조회 후 IN 조건 추가
        if (custNmFilters.isNotEmpty()) {
            val custNmValue = custNmFilters.first().value
            val custCds = salesServicePort.getCustList(custCdNm = custNmValue)
                ?.map { it.custCd }
                ?: emptyList()
            if (custCds.isEmpty()) {
                conditions.add(DSL.falseCondition())
                return conditions
            }
            conditions.add(RBS_PATIENT.CUST_CD.`in`(custCds))
        }

        // DB 컬럼 필터
        dbFilters.mapNotNull { buildDbCondition(it) }.forEach { conditions.add(it) }

        return conditions
    }

    @Suppress("UNCHECKED_CAST")
    private fun buildDbCondition(filter: FilterCondition): Condition? {
        return try {
            when (filter.field) {
                "tstReqDt" -> dateCondition(RBS_TST_ITEM.TST_REQ_DT, filter)
                "limsTatDt" -> dateCondition(RBS_TST_ITEM.LIMS_TAT_DT, filter)
                "limsRcvDtime" -> dateTimeCondition(TBS_TST_REPORT.LIMS_RCV_DTIME, filter)
                "reportCreateDtime" -> dateTimeCondition(TBS_TST_REPORT.CREATE_DTIME, filter)
                "tstReqNo" -> longCondition(RBS_TST_ITEM.TST_REQ_NO, filter)
                "supval" -> decimalCondition(RBS_TST_ITEM.SUPVAL, filter)
                "reqCanYn" -> when (filter.operator) {
                    "EQ" -> RUP_API_REQ_STG.REQ_CAN_YN.eq(filter.value.toBoolean())
                    else -> null
                }
                "tstCd" -> stringCondition(RBS_TST_ITEM.TST_CD as Field<String>, filter)
                "tstNm" -> stringCondition(BTS_ITEM.TST_NM as Field<String>, filter)
                "tstLargeCateCd" -> stringCondition(BTS_ITEM.TST_LARGE_CATE_CD as Field<String>, filter)
                "tstMediumCateCd" -> stringCondition(BTS_ITEM.TST_MEDIUM_CATE_CD as Field<String>, filter)
                "insuApplyCd" -> stringCondition(BTS_ITEM.INSU_APPLY_CD as Field<String>, filter)
                "custCd" -> stringCondition(RBS_PATIENT.CUST_CD as Field<String>, filter)
                "patNm" -> stringCondition(RBS_PATIENT.PAT_NM as Field<String>, filter)
                "tstReqDivCd" -> stringCondition(RBS_TST_ITEM.TST_REQ_DIV_CD as Field<String>, filter)
                "rstShort" -> stringCondition(TBS_TST_REPORT.RST_SHORT as Field<String>, filter)
                else -> null
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun stringCondition(field: Field<String>, filter: FilterCondition): Condition? {
        return when (filter.operator) {
            "EQ" -> field.eq(filter.value)
            "NEQ" -> field.ne(filter.value)
            "CONTAINS" -> field.containsIgnoreCase(filter.value)
            else -> null
        }
    }

    private fun dateCondition(field: Field<LocalDate>, filter: FilterCondition): Condition? {
        val date = LocalDate.parse(filter.value, DATE_FORMATTER)
        return when (filter.operator) {
            "EQ" -> field.eq(date)
            "GTE" -> field.ge(date)
            "LTE" -> field.le(date)
            else -> null
        }
    }

    private fun dateTimeCondition(field: Field<LocalDateTime>, filter: FilterCondition): Condition? {
        val dt = LocalDateTime.parse(filter.value, DATETIME_FORMATTER)
        return when (filter.operator) {
            "EQ" -> field.eq(dt)
            "GTE" -> field.ge(dt)
            "LTE" -> field.le(dt)
            else -> null
        }
    }

    private fun longCondition(field: Field<Long>, filter: FilterCondition): Condition? {
        val v = filter.value.toLong()
        return when (filter.operator) {
            "EQ" -> field.eq(v)
            "GTE" -> field.ge(v)
            "LTE" -> field.le(v)
            else -> null
        }
    }

    private fun decimalCondition(field: Field<BigDecimal>, filter: FilterCondition): Condition? {
        val v = BigDecimal(filter.value)
        return when (filter.operator) {
            "EQ" -> field.eq(v)
            "GTE" -> field.ge(v)
            "LTE" -> field.le(v)
            else -> null
        }
    }

    // ===== 정렬 필드 빌드 =====

    private fun buildSortFields(sort: Sort): List<SortField<*>> {
        if (sort.isUnsorted) return emptyList()
        return sort.mapNotNull { order ->
            val field = sortFieldMap[order.property] ?: return@mapNotNull null
            if (order.isAscending) field.asc() else field.desc()
        }
    }

    // ===== enrichment =====

    private suspend fun enrich(items: List<CustItemSalesInfo>): List<CustItemSalesInfo> {
        if (items.isEmpty()) return items

        val custCds = items.mapNotNull { it.custCd }.distinct()

        // 거래처 상세 벌크 조회 (custNm, custTypeCd, bizrno, bzoffiCd, branchCd)
        val custDetailMap = if (custCds.isNotEmpty()) {
            salesServicePort.getCustDetailsByCustCds(custCds) ?: emptyMap()
        } else emptyMap()

        // 고객검사코드 벌크 조회 (custTstCd)
        val pairs = items.mapNotNull { item ->
            if (item.custCd != null) Pair(item.custCd, item.tstCd) else null
        }.distinct()
        val custTstCdMap = if (pairs.isNotEmpty()) {
            salesServicePort.getCustTstCdBulk(pairs)
                ?.associateBy { "${it.custCd}:${it.tstCd}" }
                ?: emptyMap()
        } else emptyMap()

        // 연락처 벌크 조회 (acctChargeNm → empUserNm, phno → empUserTelNo) — custCd당 최신 1건
        val custContactMap = if (custCds.isNotEmpty()) {
            salesServicePort.getCustContactsByCustCds(custCds)
                ?.associateBy { it.custCd }
                ?: emptyMap()
        } else emptyMap()

        // 영업소명·지점명 조회 (bzoffiNm, branchNm) — bzoffiCd + branchCd 한 번에 조회
        val bzoffiCds = custDetailMap.values.mapNotNull { it.bzoffiCd }.distinct()
        val branchCds = custDetailMap.values.mapNotNull { it.branchCd }.distinct()
        val allDeptCds = (bzoffiCds + branchCds).distinct()
        val deptMap = if (allDeptCds.isNotEmpty()) {
            baseServicePort.getDepartmentsByIds(allDeptCds)
                ?.associateBy { it.deptCd }
                ?: emptyMap()
        } else emptyMap()

        items.forEach { item ->
            val detail = item.custCd?.let { custDetailMap[it] }
            if (detail != null) {
                item.custNm = detail.custNm
                item.custTypeCd = detail.custTypeCd
                item.bizrno = detail.bizrno
                item.bzoffiCd = detail.bzoffiCd
                item.branchCd = detail.branchCd
            }

            val key = "${item.custCd}:${item.tstCd}"
            item.custTstCd = custTstCdMap[key]?.custTstCd

            val contact = item.custCd?.let { custContactMap[it] }
            item.empUserNm = contact?.acctChargeNm
            item.empUserTelNo = contact?.phno ?: contact?.telno

            item.bzoffiNm = item.bzoffiCd?.let { deptMap[it]?.deptNm }
            item.branchNm = item.branchCd?.let { deptMap[it]?.deptNm }
        }

        return items
    }

    // ===== 변환 =====

    private fun formatGenomeReqNo(tstReqDt: LocalDate, tstReqNo: Long): String {
        val dtStr = tstReqDt.format(DateTimeFormatter.BASIC_ISO_DATE)
        val noStr = tstReqNo.toString()
        return "$dtStr-${noStr.dropLast(4)}-${noStr.takeLast(4)}"
    }

    private fun CustItemSalesInfo.resolveRstDisplay(): String? {
        return rstShort
            ?: rstTxt
            ?: atchGrupId?.let { "별지통보(${limsRcvDtime?.format(DateTimeFormatter.ofPattern("MM/dd")) ?: ""})" }
    }

    private fun CustItemSalesInfo.toResponse() = CustItemSalesResponse(
        genomeCustTstReqNo = formatGenomeReqNo(tstReqDt, tstReqNo),
        tstReqNo = tstReqNo,
        tstReqDt = tstReqDt,
        tstCd = tstCd,
        custTstCd = custTstCd,
        tstNm = tstNm,
        tstLargeCateCd = tstLargeCateCd,
        tstMediumCateCd = tstMediumCateCd,
        insuApplyCd = insuApplyCd,
        bzoffiCd = bzoffiCd,
        branchCd = branchCd,
        branchNm = branchNm,
        bzoffiNm = bzoffiNm,
        custCd = custCd,
        custNm = custNm,
        empUserNm = empUserNm,
        empUserTelNo = empUserTelNo,
        custTypeCd = custTypeCd,
        demandCharge = demandCharge,
        supval = supval,
        addtax = addtax,
        directAcctBar = directAcctBar,
        labsPrice = labsPrice,
        patNm = patNm,
        reqCanYn = reqCanYn,
        bizrno = bizrno,
        tstReqDivCd = tstReqDivCd,
        limsRcvDtime = limsRcvDtime,
        rstShort = resolveRstDisplay(),
        limsTatDt = limsTatDt,
    )

    private fun CustItemSalesInfo.toExcelResponse() = CustItemSalesExcelResponse(
        genomeCustTstReqNo = formatGenomeReqNo(tstReqDt, tstReqNo),
        tstReqNo = tstReqNo,
        tstReqDt = tstReqDt.format(DATE_FORMATTER),
        tstCd = tstCd,
        custTstCd = custTstCd,
        tstNm = tstNm,
        tstLargeCateCd = tstLargeCateCd,
        tstMediumCateCd = tstMediumCateCd,
        insuApplyCd = insuApplyCd,
        bzoffiCd = bzoffiCd,
        branchCd = branchCd,
        branchNm = branchNm,
        bzoffiNm = bzoffiNm,
        custCd = custCd,
        custNm = custNm,
        empUserNm = empUserNm,
        empUserTelNo = empUserTelNo,
        custTypeCd = custTypeCd,
        demandCharge = demandCharge,
        supval = supval,
        addtax = addtax,
        directAcctBar = directAcctBar,
        labsPrice = labsPrice,
        patNm = patNm,
        reqCanYn = if (reqCanYn == true) "Y" else "N",
        bizrno = bizrno,
        tstReqDivCd = tstReqDivCd,
        limsRcvDtime = limsRcvDtime?.format(DATETIME_FORMATTER),
        rstShort = resolveRstDisplay(),
        limsTatDt = limsTatDt?.format(DATE_FORMATTER),
    )
}
