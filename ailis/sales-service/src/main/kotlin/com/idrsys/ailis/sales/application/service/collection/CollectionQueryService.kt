package com.idrsys.ailis.sales.application.service.collection

import com.idrsys.ailis.sales.application.dto.request.collection.BankDepositSearchParam
import com.idrsys.ailis.sales.application.dto.request.collection.CardPaymentSearchParam
import com.idrsys.ailis.sales.application.dto.request.billing.DemandSearchParam
import com.idrsys.ailis.sales.application.dto.request.billing.CLCD
import com.idrsys.ailis.sales.application.dto.response.AllocationLine
import com.idrsys.ailis.sales.application.dto.response.BankDepositResponse
import com.idrsys.ailis.sales.application.dto.response.CardPaymentResponse
import com.idrsys.ailis.sales.application.dto.response.CollectionAllocationResponse
import com.idrsys.ailis.sales.application.dto.response.CollectionBillDetailResponse
import com.idrsys.ailis.sales.application.dto.response.CollectionBillListResponse
import com.idrsys.ailis.sales.application.dto.response.CollectionLedgerResponse
import com.idrsys.ailis.sales.application.dto.response.CollectionLedgerTransaction
import com.idrsys.ailis.sales.application.dto.response.PaymentAllocation
import com.idrsys.ailis.sales.application.required.external.BaseServicePort
import com.idrsys.ailis.sales.application.required.external.ReqServicePort
import com.idrsys.ailis.sales.application.required.repository.billing.DemandRepository
import com.idrsys.ailis.sales.domain.model.Demand
import com.idrsys.ailis.sales.application.required.repository.collection.BankDepositRepository
import com.idrsys.ailis.sales.application.required.repository.collection.CardPaymentRepository
import com.idrsys.ailis.sales.application.required.repository.collection.CollectionBillDetailRepository
import com.idrsys.ailis.sales.application.required.repository.collection.CollectionBillRepository
import com.idrsys.ailis.sales.application.required.repository.collection.CollectionLedgerRepository
import com.idrsys.ailis.sales.application.required.repository.cust.CustCustomRepository
import com.idrsys.ailis.sales.application.usecase.collection.CollectionQueryUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.LocalDate

/**
 * Collection Query Service
 *
 * Implements read operations for collection domain
 */
@Service
@Transactional(readOnly = true)
class CollectionQueryService(
    private val collectionLedgerRepository: CollectionLedgerRepository,
    private val collectionBillRepository: CollectionBillRepository,
    private val cardPaymentRepository: CardPaymentRepository,
    private val bankDepositRepository: BankDepositRepository,
    private val custCustomRepository: CustCustomRepository,
    private val baseServicePort: BaseServicePort,
    private val reqServicePort: ReqServicePort,
    private val demandRepository: DemandRepository,
    private val collectionBillDetailRepository: CollectionBillDetailRepository,
) : CollectionQueryUseCase {

    /**
     * Get collection ledger for customer
     *
     * Business Rules:
     * 1. 대표/부속 통합발행 그룹을 단일 원장으로 정산 (BillingQueryService와 동일 resolver 사용)
     * 2. 청구(demand)는 쿼리 시점 가상 분배 — req-service의 CLCD_Y 데이터로 custCd별 금액 산출.
     *    스키마 변경 없음; 저장된 통합 demand 1건을 조회 시 분해한다.
     * 3. 수금(collection)은 기존 그대로 custCd별 colledger 행을 사용.
     * 4. 머지 후 Kotlin에서 날짜 오름차순 + 청구→수금 순으로 정렬, 누적 잔액 계산.
     * 5. AR balance = Σ demandAmt - Σ collectAmt
     */
    override suspend fun getCollectionLedger(custCd: String, startDt: LocalDate?, endDt: LocalDate?): CollectionLedgerResponse {
        // 1. billingKey / constituentCustCds 해소
        val rprsBillingInfoMap = custCustomRepository.findRprsBillingInfoByCustCds(listOf(custCd))
        val billingInfo = rprsBillingInfoMap[custCd]
        val billingKey = if (billingInfo?.rprsAcctBillCombPublYn == true && billingInfo.rprsCustCd != custCd) {
            billingInfo.rprsCustCd
        } else {
            custCd
        }
        val constituentCustCds = custCustomRepository.findConstituentCustCds(billingKey)

        // 2. 수금 행 조회 (div=1, custCd별 집계 — 잔액 미포함)
        val collectionRows = collectionLedgerRepository.findCollectionTransactionRows(constituentCustCds)

        // 3. 청구(demand) 목록 조회 (billingKey 기준, 프론트 전달 기간)
        val demands = demandRepository.findDemands(
            DemandSearchParam(
                clcdYn = CLCD.CLCD_Y,
                custCd = billingKey,
                startDt = startDt ?: LocalDate.of(2000, 1, 1),
                endDt = endDt ?: LocalDate.of(9999, 12, 31)
            )
        ).toList().sortedBy { it.demandDt }

        // 4. 청구 가상 행 생성 — 통합발행 그룹이면 req-service per-custCd 금액으로 분배
        val isGroup = constituentCustCds.size > 1
        val demandRows = mutableListOf<CollectionLedgerTransaction>()

        for (demand in demands) {
            if (isGroup) {
                // req-service에서 해당 기간의 custCd별 마감 수가 조회
                val summaries = reqServicePort.getClosedDemandSummary(
                    demand.demandStartDt, demand.demandEndDt, constituentCustCds
                )

                // demandType("30"=선수금→RQDV_PR, 그 외=일반) + crcyCd 기준 필터
                val matched = summaries.filter { s ->
                    val tstReqDivMatch = if (demand.demandType == "30") {
                        s.tstReqDivCd == "RQDV_PR"
                    } else {
                        s.tstReqDivCd != "RQDV_PR"
                    }
                    val crcyMatch = demand.crcyCd == null || s.crcyCd == demand.crcyCd
                    tstReqDivMatch && crcyMatch
                }

                if (matched.isNotEmpty()) {
                    // custCd별 가상 청구 행 생성
                    matched.forEach { s ->
                        val virtualId = "${demand.colledgerId ?: demand.demandId ?: "vd"}-${s.custCd}"
                        demandRows.add(
                            CollectionLedgerTransaction(
                                colledgerId = virtualId,
                                custCd = s.custCd,
                                custNm = null,
                                isRprs = (s.custCd == billingKey),
                                colbillDt = demand.demandDt,
                                division = "청구",
                                colbillItemNm = null,
                                colbillAmt = s.demandCharge,
                                demandAmt = s.demandCharge,
                                collectAmt = BigDecimal.ZERO,
                                balance = BigDecimal.ZERO,
                                advreceYn = false
                            )
                        )
                    }
                } else {
                    // req-service 데이터 없음 → 대표 1건으로 폴백
                    demandRows.add(makeSingleDemandRow(demand, billingKey))
                }
            } else {
                // 단독 거래처 → 대표 1건 그대로
                demandRows.add(makeSingleDemandRow(demand, billingKey))
            }
        }

        // 5. custNm 맵 조회
        val custNmMap = custCustomRepository.findCustNmByCustCd(constituentCustCds)

        // 6. 청구 + 수금 머지 후 정렬 (날짜 오름차순 → 청구 먼저 → custCd 오름차순)
        val allRows = (demandRows + collectionRows)
            .sortedWith(compareBy(
                { it.colbillDt },
                { if (it.division == "청구") 0 else 1 },
                { it.custCd }
            ))

        // 7. custNm / isRprs 채우기 + Kotlin 누적 잔액 계산
        var runningBalance = BigDecimal.ZERO
        val finalRows = allRows.map { row ->
            runningBalance += row.demandAmt - row.collectAmt
            row.copy(
                custNm = custNmMap[row.custCd]?.custNm,
                isRprs = (row.custCd == billingKey),
                balance = runningBalance
            )
        }

        // 8. 합계
        val totalDemandAmt = finalRows
            .filter { it.division == "청구" }
            .fold(BigDecimal.ZERO) { acc, t -> acc + t.colbillAmt }
        val totalCollectionAmt = finalRows
            .filter { it.division == "수금" }
            .fold(BigDecimal.ZERO) { acc, t -> acc + t.colbillAmt }

        val cust = custCustomRepository.findByCustCd(billingKey)

        return CollectionLedgerResponse(
            custCd = billingKey,
            custNm = cust?.custNm,
            bizrno = cust?.bizrno,
            transactions = finalRows,
            totalDemandAmt = totalDemandAmt,
            totalCollectionAmt = totalCollectionAmt,
            arBalance = totalDemandAmt - totalCollectionAmt
        )
    }

    /** 단일 custCd(대표) 기준 demand → 청구 트랜잭션 행 생성 */
    private fun makeSingleDemandRow(demand: Demand, billingKey: String): CollectionLedgerTransaction {
        val colledgerId = demand.colledgerId
            ?: demand.demandId?.let { "demand-$it" }
            ?: "demand-${demand.demandDt}"
        return CollectionLedgerTransaction(
            colledgerId = colledgerId,
            custCd = billingKey,
            custNm = null,
            isRprs = true,
            colbillDt = demand.demandDt,
            division = "청구",
            colbillItemNm = null,
            colbillAmt = demand.demandCharge,
            demandAmt = demand.demandCharge,
            collectAmt = BigDecimal.ZERO,
            balance = BigDecimal.ZERO,
            advreceYn = false
        )
    }

    /**
     * Get card payment list (unregistered or all)
     */
    override fun getCardPaymentList(
        searchParam: CardPaymentSearchParam
    ): Flow<CardPaymentResponse> {
        return cardPaymentRepository.findCardPayments(searchParam)
            .map { CardPaymentResponse.from(it) }
    }

    /**
     * Get bank deposit list (unregistered or all)
     */
    override suspend fun getBankDepositList(
        searchParam: BankDepositSearchParam
    ): Flow<BankDepositResponse> {
        val systemCodes = baseServicePort.getChildrenSystemCodes(listOf("CRCY")) ?: emptyMap()
        val crcyNmByCd = systemCodes["CRCY"]?.associate { it.cd to it.cdNm } ?: emptyMap()
        return bankDepositRepository.findBankDeposits(searchParam)
            .map { BankDepositResponse.from(it).copy(crcyNm = crcyNmByCd[it.crcyCd]) }
    }

    /**
     * Get collection bills generated from a card payment
     */
    override suspend fun getColbillsByCardPayId(cardPayId: String): Flow<CollectionBillListResponse> {
        val payMethodNmByCd = resolvePayMethodNames()
        return collectionBillRepository.findByCardPayId(cardPayId)
            .map { bill -> bill.copy(payMethodNm = payMethodNmByCd[bill.payMethodCd]) }
    }

    /**
     * Get collection bills generated from a bank deposit
     */
    override suspend fun getColbillsByBankDepositId(bankDepositId: String): Flow<CollectionBillListResponse> {
        val payMethodNmByCd = resolvePayMethodNames()
        return collectionBillRepository.findByBankDepositId(bankDepositId)
            .map { bill -> bill.copy(payMethodNm = payMethodNmByCd[bill.payMethodCd]) }
    }

    /**
     * Get collection allocation (수금→청구 FIFO 가상 할당, 조회 전용)
     *
     * colbill detail 테이블 없이 쿼리 시점 FIFO 매칭으로 계산됨.
     * 청구는 demand_dt 오름차순(오래된 것 먼저), 수금은 colbill_dt 오름차순으로 정렬해 소진.
     * 저장하지 않으며 매 조회마다 재계산됨.
     */
    override suspend fun getCollectionAllocation(
        custCd: String,
        startDt: LocalDate?,
        endDt: LocalDate?
    ): CollectionAllocationResponse {
        // 대표/부속 그룹 해소 (getCollectionLedger와 동일 로직)
        val rprsBillingInfoMap = custCustomRepository.findRprsBillingInfoByCustCds(listOf(custCd))
        val billingInfo = rprsBillingInfoMap[custCd]
        val billingKey = if (billingInfo?.rprsAcctBillCombPublYn == true && billingInfo.rprsCustCd != custCd) {
            billingInfo.rprsCustCd
        } else {
            custCd
        }
        val constituentCustCds = custCustomRepository.findConstituentCustCds(billingKey)

        val effectiveStartDt = startDt ?: LocalDate.of(2000, 1, 1)
        val effectiveEndDt = endDt ?: LocalDate.now()

        // 청구 목록 (대표 custCd 기준, demand_dt 오름차순)
        val demands = demandRepository.findDemands(
            DemandSearchParam(
                clcdYn = CLCD.CLCD_Y,
                startDt = effectiveStartDt,
                endDt = effectiveEndDt,
                custCd = billingKey
            )
        ).toList().sortedBy { it.demandDt }

        // 수금 목록 (대표+부속 전체 custCd, colbill_dt 오름차순 — DB 정렬)
        val colbills = collectionBillRepository.findByCustCdIn(constituentCustCds).toList()

        val cust = custCustomRepository.findByCustCd(billingKey)

        // FIFO 매칭: 수금(오래된 것 먼저)을 청구(오래된 것 먼저)에 순서대로 할당
        // demand별 잔여 미수 추적
        val demandRemaining = demands.associate { it.demandId!! to it.demandCharge }.toMutableMap()
        // (demandId → List<PaymentAllocation>)
        val demandPayments = demands.associate { it.demandId!! to mutableListOf<PaymentAllocation>() }.toMutableMap()
        var advanceAmt = BigDecimal.ZERO

        for (colbill in colbills) {
            var colbillRemaining = colbill.payAmt
            for (demand in demands) {
                if (colbillRemaining <= BigDecimal.ZERO) break
                val remaining = demandRemaining[demand.demandId!!] ?: BigDecimal.ZERO
                if (remaining <= BigDecimal.ZERO) continue
                val allocated = colbillRemaining.min(remaining)
                demandRemaining[demand.demandId!!] = remaining - allocated
                colbillRemaining -= allocated
                demandPayments[demand.demandId!!]!!.add(
                    PaymentAllocation(
                        colbillId = colbill.colbillId!!,
                        custCd = colbill.custCd,
                        colbillDt = colbill.colbillDt,
                        totalPayAmt = colbill.payAmt,
                        allocatedAmt = allocated
                    )
                )
            }
            advanceAmt += colbillRemaining   // 모든 demand 소진 후 남은 금액 = 선수금
        }

        val allocations = demands.map { demand ->
            val allocated = demand.demandCharge - (demandRemaining[demand.demandId!!] ?: BigDecimal.ZERO)
            AllocationLine(
                demandId = demand.demandId!!,
                demandDt = demand.demandDt,
                demandStartDt = demand.demandStartDt,
                demandEndDt = demand.demandEndDt,
                demandCharge = demand.demandCharge,
                allocatedAmt = allocated,
                remainingAmt = demandRemaining[demand.demandId!!] ?: BigDecimal.ZERO,
                payments = demandPayments[demand.demandId!!] ?: emptyList()
            )
        }

        val totalDemandCharge = demands.fold(BigDecimal.ZERO) { acc, d -> acc + d.demandCharge }
        val totalCollected = colbills.fold(BigDecimal.ZERO) { acc, c -> acc + c.payAmt }

        return CollectionAllocationResponse(
            billingKey = billingKey,
            custNm = cust?.custNm,
            totalDemandCharge = totalDemandCharge,
            totalCollected = totalCollected,
            arBalance = totalDemandCharge - totalCollected,
            advanceAmt = advanceAmt,
            allocations = allocations
        )
    }

    /**
     * Get per-customer detail breakdown for a single colbill (수금상세 조회).
     *
     * Returns sbl_colbill_detail rows joined with cust_mst.cust_nm.
     * Used by both the 입금목록 drill-down and the 거래내역 수금행 drill-down.
     */
    override suspend fun getCollectionBillDetails(colbillId: String): List<CollectionBillDetailResponse> {
        val details = collectionBillDetailRepository.findDetailsWithCustNm(listOf(colbillId)).toList()
        if (details.isEmpty()) return emptyList()

        // billingKey 해소 — master colbill의 custCd 기준
        val masterColbill = collectionBillRepository.findById(colbillId)
        val masterCustCd = masterColbill?.custCd ?: return details

        val rprsBillingInfoMap = custCustomRepository.findRprsBillingInfoByCustCds(listOf(masterCustCd))
        val billingInfo = rprsBillingInfoMap[masterCustCd]
        val billingKey = if (billingInfo?.rprsAcctBillCombPublYn == true && billingInfo.rprsCustCd != masterCustCd) {
            billingInfo.rprsCustCd
        } else {
            masterCustCd
        }

        return details.map { it.copy(isRprs = it.custCd == billingKey) }
    }

    private suspend fun resolvePayMethodNames(): Map<String, String> {
        val systemCodes = baseServicePort.getChildrenSystemCodes(listOf("PMMT")) ?: emptyMap()
        return systemCodes["PMMT"]?.associate { it.cd to it.cdNm } ?: emptyMap()
    }
}
