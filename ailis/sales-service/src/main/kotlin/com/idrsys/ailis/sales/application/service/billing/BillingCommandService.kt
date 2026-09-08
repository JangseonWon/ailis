package com.idrsys.ailis.sales.application.service.billing

import com.idrsys.ailis.sales.application.dto.request.billing.CreateDemandCommand
import com.idrsys.ailis.sales.application.dto.request.billing.RecalculateBillingCommand
import com.idrsys.ailis.sales.application.dto.request.billing.SapInvcPostingRow
import com.idrsys.ailis.sales.application.dto.request.billing.SendSalesStatementBatchCommand
import com.idrsys.ailis.sales.application.dto.request.billing.UpdateDemandMemoCommand
import com.idrsys.ailis.sales.application.dto.response.CancelDemandResponse
import com.idrsys.ailis.sales.application.dto.response.CreateDemandResponse
import com.idrsys.ailis.sales.application.dto.response.RecalculateBillingResponse
import com.idrsys.ailis.sales.application.dto.response.SalesSlipProgress
import com.idrsys.ailis.sales.application.dto.response.SendSalesStatementBatchResponse
import com.idrsys.ailis.sales.application.dto.response.SendSalesStatementBatchResult
import com.idrsys.ailis.sales.application.dto.response.UpdateDemandMemoResponse
import com.idrsys.ailis.sales.application.required.external.BaseServicePort
import com.idrsys.ailis.sales.application.required.external.ReqServicePort
import com.idrsys.ailis.sales.application.required.repository.billing.DemandHstRepository
import com.idrsys.ailis.sales.application.required.repository.billing.DemandRepository
import com.idrsys.ailis.sales.application.required.repository.collection.CollectionLedgerHstRepository
import com.idrsys.ailis.sales.application.required.repository.collection.CollectionLedgerRepository
import com.idrsys.ailis.sales.application.required.repository.cust.CustCustomRepository
import com.idrsys.ailis.sales.application.required.sap.InvoiceErpPort
import com.idrsys.ailis.sales.application.usecase.billing.BillingCommandUseCase
import com.idrsys.ailis.sales.domain.model.CollectionLedger
import com.idrsys.ailis.sales.domain.model.CollectionLedgerHst
import com.idrsys.ailis.sales.domain.model.Demand
import com.idrsys.ailis.sales.domain.model.DemandHst
import com.idrsys.web.exception.UserDefinedException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.toList
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Billing Command Service
 *
 * Implements write operations for billing domain following TDD approach
 */
@Service
@Transactional
class BillingCommandService(
    private val demandRepository: DemandRepository,
    private val demandHstRepository: DemandHstRepository,
    private val collectionLedgerRepository: CollectionLedgerRepository,
    private val collectionLedgerHstRepository: CollectionLedgerHstRepository,
    private val reqServicePort: ReqServicePort,
    private val custCustomRepository: CustCustomRepository,
    private val invoiceErpPort: InvoiceErpPort,
    private val baseServicePort: BaseServicePort,
) : BillingCommandUseCase {

    /**
     * Create demand (청구 마감)
     *
     * Business Rules:
     * 1. Create demand entity with provided data
     * 2. Create collection ledger entry (division code "0")
     * 3. Update all test requests with closing information
     *
     * Transaction boundary: All operations must succeed or rollback
     */
    override suspend fun createDemand(command: CreateDemandCommand, adminId: String): CreateDemandResponse {
        // 1. 고객 조회 및 SAP 거래처 코드 검증
        val cust = custCustomRepository.findByCustCd(command.custCd)
            ?: throw UserDefinedException("CUST_NOT_FOUND", "고객을 찾을 수 없습니다: ${command.custCd}")

        val sapCustCd = cust.sapCustCd
        if (sapCustCd.isNullOrBlank()) {
            throw UserDefinedException(
                "SAP_CUST_CD_NOT_FOUND",
                "SAP 거래처 연동실패(고객관리-ERP 코드확인)"
            )
        }

        // 2. Check for overlapping demand period
        val demandType = command.demandType ?: "10"
        if (demandRepository.existsOverlappingDemand(
                command.custCd, command.demandStartDt, command.demandEndDt, demandType)) {
            throw UserDefinedException(
                "DUPLICATE_DEMAND",
                "청구 기간이 겹치는 청구서가 이미 존재합니다."
            )
        }

        // 3. demand_charge는 항상 supval+addtax로 파생 (SAP wrbtr/wmwst 기준과 통일, command.demandCharge 미신뢰)
        val demandCharge = command.supval + command.addtax
        val dscntRate = Demand.dscntRateOf(command.stndPrice, demandCharge)

        // 4. Create demand entity
        // crcyCd: command에서 전달된 값(예: 'CRCY_KRW') 그대로 저장 — 의뢰내역 필터와 일치시키기 위해
        val demand = Demand(
            demandId = null,
            demandDt = command.demandDt,
            demandStartDt = command.demandStartDt,
            demandEndDt = command.demandEndDt,
            custCd = command.custCd,
            stndPrice = command.stndPrice,
            supval = command.supval,
            addtax = command.addtax,
            demandCharge = demandCharge,
            dscntRate = dscntRate,
            insurePrice = command.insurePrice,
            sapCustCd = sapCustCd,
            invcRecpEmailAddr = command.invcRecpEmailAddr,
            demandMemo = command.demandMemo,
            demandCreatorEmpNo = adminId,
            creator = adminId,
            createDtime = LocalDateTime.now(),
            updater = adminId,
            updateDtime = LocalDateTime.now(),
            billPublYn = cust.billPublYn,
            crcyCd = command.crcyCd,
            frgnCrcyAmt = command.frgnCrcyAmt,
            demandType = command.demandType
        )
        demand.setAsNew()

        // 5. Create collection ledger entry for demand
        val ledger = CollectionLedger.createForDemand(
            custCd = command.custCd,
            demandDt = command.demandDt,
            demandCharge = demandCharge,
            creator = adminId
        )

        val savedLedger = collectionLedgerRepository.save(ledger)
        collectionLedgerHstRepository.save(CollectionLedgerHst.of(savedLedger, "HST_C", "청구 생성", adminId, LocalDateTime.now()))

        // 6. Assign colledgerId to demand and save
        demand.assignColledgerId(savedLedger.colledgerId!!)
        val savedDemand = demandRepository.save(demand)

        // 7. Update test requests with closing information
        // demandType '30' → RQDV_PR, '10' → NON_PR (CASE WHEN 분기와 동일한 로직)
        val tstReqDivCd = if (command.demandType == "30") "RQDV_PR" else "NON_PR"
        val constituentCustCds = custCustomRepository.findConstituentCustCds(command.custCd)
        val createdRequestCount = reqServicePort.updateTstItemClosingInfo(
            custCds = constituentCustCds,
            startDt = command.demandStartDt,
            endDt = command.demandEndDt,
            exrtId = command.exrtId,
            stndExrt = command.stndExrt,
            closingMemo = null,
            closingUser = adminId,
            tstReqDivCd = tstReqDivCd,
            crcyCd = command.crcyCd,
        )

        // 8. Save demand history snapshot (모든 생성 작업 완료 후)
        demandHstRepository.save(DemandHst(
            hstCd = "HST_C",
            hstMemo = "청구 생성",
            worker = adminId,
            workDtime = LocalDateTime.now(),
            demandId = savedDemand.demandId!!,
            demandDt = savedDemand.demandDt,
            custCd = savedDemand.custCd,
            demandStartDt = savedDemand.demandStartDt,
            demandEndDt = savedDemand.demandEndDt,
            stndPrice = savedDemand.stndPrice,
            supval = savedDemand.supval,
            demandCharge = savedDemand.demandCharge,
            addtax = savedDemand.addtax,
            dscntRate = savedDemand.dscntRate,
            demandCreateDtime = savedDemand.demandCreateDtime,
            demandCreatorEmpNo = savedDemand.demandCreatorEmpNo,
            insurePrice = savedDemand.insurePrice,
            invcOutputDtime = savedDemand.invcOutputDtime,
            invcOutputEmpno = savedDemand.invcOutputEmpno,
            slstmtNo = savedDemand.slstmtNo,
            slstmtSendDt = savedDemand.slstmtSendDt,
            slstmtSendEmpNo = savedDemand.slstmtSendEmpNo,
            demandMemo = savedDemand.demandMemo,
            sapCustCd = savedDemand.sapCustCd,
            billPublYn = savedDemand.billPublYn,
            invcRecpEmailAddr = savedDemand.invcRecpEmailAddr,
            creator = savedDemand.creator,
            createDtime = savedDemand.createDtime,
            updater = savedDemand.updater,
            updateDtime = savedDemand.updateDtime,
            colledgerId = savedDemand.colledgerId,
            crcyCd = savedDemand.crcyCd,
            frgnCrcyAmt = savedDemand.frgnCrcyAmt,
            demandType = savedDemand.demandType,
        ))

        // 9. Return response
        return CreateDemandResponse(
            demandId = savedDemand.demandId.toString(),
            custCd = savedDemand.custCd,
            demandDt = savedDemand.demandDt,
            demandCharge = savedDemand.demandCharge,
            colledgerId = savedLedger.colledgerId.toString(),
            createdRequestCount = createdRequestCount
        )
    }

    /**
     * Cancel demand (청구 취소)
     *
     * Business Rules:
     * 1. Demand can only be cancelled before ERP statement is sent
     * 2. Delete demand entity and associated ledger
     * 3. Release all test requests (reset closing information)
     *
     * Transaction boundary: All operations must succeed or rollback
     */
    override suspend fun cancelDemand(demandId: String, adminId: String): CancelDemandResponse {
        // 1. Find demand
        val demand = demandRepository.findById(demandId)
            ?: throw UserDefinedException("DEMAND_NOT_FOUND", "청구서를 찾을 수 없습니다: $demandId")

        val now = LocalDateTime.now()

        // 3. Delete associated collection ledger using colledgerId (save history first)
        demand.colledgerId?.let { colledgerId ->
            val ledger = collectionLedgerRepository.findById(colledgerId)
            if (ledger != null) {
                collectionLedgerHstRepository.save(CollectionLedgerHst.of(ledger, "HST_D", "청구 취소", adminId, now))
                collectionLedgerRepository.delete(ledger)
            }
        }

        // 4. Save demand history snapshot (cancel)
        demandHstRepository.save(DemandHst(
            hstCd = "HST_D",
            hstMemo = "청구 취소",
            worker = adminId,
            workDtime = now,
            demandId = demand.demandId!!,
            demandDt = demand.demandDt,
            custCd = demand.custCd,
            demandStartDt = demand.demandStartDt,
            demandEndDt = demand.demandEndDt,
            stndPrice = demand.stndPrice,
            supval = demand.supval,
            demandCharge = demand.demandCharge,
            addtax = demand.addtax,
            dscntRate = demand.dscntRate,
            demandCreateDtime = demand.demandCreateDtime,
            demandCreatorEmpNo = demand.demandCreatorEmpNo,
            insurePrice = demand.insurePrice,
            invcOutputDtime = demand.invcOutputDtime,
            invcOutputEmpno = demand.invcOutputEmpno,
            slstmtNo = demand.slstmtNo,
            slstmtSendDt = demand.slstmtSendDt,
            slstmtSendEmpNo = demand.slstmtSendEmpNo,
            demandMemo = demand.demandMemo,
            sapCustCd = demand.sapCustCd,
            billPublYn = demand.billPublYn,
            invcRecpEmailAddr = demand.invcRecpEmailAddr,
            creator = demand.creator,
            createDtime = demand.createDtime,
            updater = demand.updater,
            updateDtime = demand.updateDtime,
            colledgerId = demand.colledgerId,
            crcyCd = demand.crcyCd,
            frgnCrcyAmt = demand.frgnCrcyAmt,
            demandType = demand.demandType,
        ))

        // 5. Release test requests (reset closing information)
        // demandType '30' → RQDV_PR, '10' → NON_PR — 생성 시와 동일한 분기 로직
        val tstReqDivCd = if (demand.demandType == "30") "RQDV_PR" else "NON_PR"
        val constituentCustCds = custCustomRepository.findConstituentCustCds(demand.custCd)
        val releasedRequestCount = reqServicePort.releaseTstItemClosingInfo(
            custCds = constituentCustCds,
            startDt = demand.demandStartDt,
            endDt = demand.demandEndDt,
            updater = adminId,
            tstReqDivCd = tstReqDivCd,
            crcyCd = demand.crcyCd,
        )

        // 6. Delete demand
        demandRepository.delete(demand)

        // 7. Return response
        return CancelDemandResponse(
            demandId = demandId,
            cancelled = true,
            releasedRequestCount = releasedRequestCount
        )
    }

    /**
     * Send sales statements to ERP in batch (매출전표 배치 생성)
     *
     * Business Rules:
     * 1. 이미 전송된 건(slstmtNo != null)은 스킵
     * 2. 1 RFC 호출로 N건 배치 처리
     * 3. LISGC (1-based 5자리 index)로 응답 row와 입력 demandId 매칭
     * 4. 부분 성공 허용 — 성공한 건만 저장
     */
    override fun sendSalesStatementBatchFlow(
        command: SendSalesStatementBatchCommand,
        adminId: String
    ): Flow<SalesSlipProgress> = flow {
        val formatter = DateTimeFormatter.ofPattern("yyyyMMdd")
        val lisgcPrefix = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmm"))

        // 1. demand 조회 + 이미 전송된 건 필터
        data class DemandWithIndex(val index: Int, val demand: Demand, val lisgc: String)

        val validItems = mutableListOf<DemandWithIndex>()
        val skippedResults = mutableListOf<SendSalesStatementBatchResult>()

        command.demandIds.forEachIndexed { idx, demandId ->
            val demand = demandRepository.findById(demandId)
            when {
                demand == null -> skippedResults += SendSalesStatementBatchResult(
                    demandId = demandId, sent = false, message = "청구서를 찾을 수 없습니다."
                )
                demand.slstmtNo != null -> skippedResults += SendSalesStatementBatchResult(
                    demandId = demandId, sent = false,
                    message = "이미 ERP 매출전표가 생성되었습니다: ${demand.slstmtNo}"
                )
                else -> validItems += DemandWithIndex(
                    index = idx,
                    demand = demand,
                    lisgc = lisgcPrefix + (validItems.size + 1).toString().padStart(3, '0')
                )
            }
        }

        val totalCount = validItems.size

        if (validItems.isEmpty()) {
            emit(SalesSlipProgress(current = 0, total = 0, done = true, sentCount = 0, failedCount = skippedResults.size, results = skippedResults))
            return@flow
        }

        // 2. 고객 정보 일괄 조회
        val custCds = validItems.map { it.demand.custCd }.distinct()
        val custMap = custCds.mapNotNull { custCustomRepository.findByCustCd(it) }
            .associateBy { it.custCd }

        val dummyBizrnos = baseServicePort.getBzValItemVal01List("SAPDUMMY").toSet()

        emit(SalesSlipProgress(current = 0, total = totalCount, done = false, message = "준비 완료"))

        // 3. 건별 RFC 호출
        val sentResults = mutableListOf<SendSalesStatementBatchResult>()

        for ((idx, item) in validItems.withIndex()) {
            val demand = item.demand
            val cust = custMap[demand.custCd]
            val bizrno = cust?.bizrno?.replace("-", "") ?: ""
            val custNm = cust?.custNm ?: demand.custCd

            // sgtxt 조립
            val constituentCustCds = custCustomRepository.findConstituentCustCds(demand.custCd)
            val tstReqDivCd = if (demand.demandType == "30") "RQDV_PR" else null
            val requests = reqServicePort.getBillingRequests(
                startDt = demand.demandStartDt,
                endDt = demand.demandEndDt,
                custCds = constituentCustCds,
                closingCd = "CLCD_Y",
                tstReqDivCd = tstReqDivCd,
                crcyCd = demand.crcyCd,
                includeCancelled = true,
            ).toList()

            val reqCount = requests.size
            val firstItem = requests
                .sortedWith(compareBy({ it.tstReqDt }, { it.tstReqNo }, { it.tstCd }))
                .firstOrNull()
            val sgtxt = if (firstItem != null) {
                val itemNm = firstItem.tstNm ?: firstItem.tstCd
                val raw = "${itemNm} 외 ${reqCount}건"
                if (raw.length > 50) raw.take(50) else raw
            } else {
                "${custNm} 검사비"
            }

            val row = SapInvcPostingRow(
                lisgc = item.lisgc,
                xref1 = demand.custCd.takeLast(6),
                debcl = demand.demandType ?: "10",
                budat = demand.demandDt.format(formatter),
                xnegp = "",
                xblnr = bizrno,
                mwskz = if (bizrno in dummyBizrnos) "A4" else "A1",
                kostl = "0033020102",
                aufnr = "",
                waers = "KRW",
                wrbtr = demand.supval,
                wmwst = demand.addtax,
                bupla = "3300",
                zuonr = demand.custCd,
                xref2 = "20",
                xref3 = if (demand.billPublYn) "E" else " ",
                email = demand.invcRecpEmailAddr ?: "",
                sgtxt = sgtxt,
                kidno = cust?.custNm ?: "",
            )

            // SAP 로그테이블 lock 방지
            if (sentResults.isNotEmpty()) kotlinx.coroutines.delay(1000)

            val sapResult = invoiceErpPort.postInvoices(listOf(row)).firstOrNull()

            val result = when {
                sapResult == null -> SendSalesStatementBatchResult(
                    demandId = demand.demandId!!, sent = false, message = "SAP 응답이 없습니다."
                )
                sapResult.rtc == "E" -> SendSalesStatementBatchResult(
                    demandId = demand.demandId!!, sent = false,
                    message = "SAP 전기 오류 [${sapResult.rtc}]: ${sapResult.msg ?: "알 수 없는 오류"}"
                )
                sapResult.belnr.isNullOrBlank() -> SendSalesStatementBatchResult(
                    demandId = demand.demandId!!, sent = false,
                    message = "SAP에서 전표번호가 반환되지 않았습니다."
                )
                else -> {
                    demand.sendSalesStatement(sapResult.belnr, adminId)
                    val savedDemand = demandRepository.save(demand)
                    demandHstRepository.save(DemandHst(
                        hstCd = "HST_M",
                        hstMemo = "매출전표 생성",
                        worker = adminId,
                        workDtime = LocalDateTime.now(),
                        demandId = savedDemand.demandId!!,
                        demandDt = savedDemand.demandDt,
                        custCd = savedDemand.custCd,
                        demandStartDt = savedDemand.demandStartDt,
                        demandEndDt = savedDemand.demandEndDt,
                        stndPrice = savedDemand.stndPrice,
                        supval = savedDemand.supval,
                        demandCharge = savedDemand.demandCharge,
                        addtax = savedDemand.addtax,
                        dscntRate = savedDemand.dscntRate,
                        demandCreateDtime = savedDemand.demandCreateDtime,
                        demandCreatorEmpNo = savedDemand.demandCreatorEmpNo,
                        insurePrice = savedDemand.insurePrice,
                        invcOutputDtime = savedDemand.invcOutputDtime,
                        invcOutputEmpno = savedDemand.invcOutputEmpno,
                        slstmtNo = savedDemand.slstmtNo,
                        slstmtSendDt = savedDemand.slstmtSendDt,
                        slstmtSendEmpNo = savedDemand.slstmtSendEmpNo,
                        demandMemo = savedDemand.demandMemo,
                        sapCustCd = savedDemand.sapCustCd,
                        billPublYn = savedDemand.billPublYn,
                        invcRecpEmailAddr = savedDemand.invcRecpEmailAddr,
                        creator = savedDemand.creator,
                        createDtime = savedDemand.createDtime,
                        updater = savedDemand.updater,
                        updateDtime = savedDemand.updateDtime,
                        colledgerId = savedDemand.colledgerId,
                        crcyCd = savedDemand.crcyCd,
                        frgnCrcyAmt = savedDemand.frgnCrcyAmt,
                        demandType = savedDemand.demandType,
                    ))
                    SendSalesStatementBatchResult(
                        demandId = savedDemand.demandId!!,
                        sent = true,
                        slstmtNo = sapResult.belnr,
                        message = "전송 완료"
                    )
                }
            }
            sentResults += result

            emit(SalesSlipProgress(
                current = idx + 1,
                total = totalCount,
                done = false,
                demandId = demand.demandId,
                custNm = custNm,
                message = if (result.sent) "전송 완료" else result.message,
            ))
        }

        val allResults = skippedResults + sentResults
        emit(SalesSlipProgress(
            current = totalCount,
            total = totalCount,
            done = true,
            sentCount = sentResults.count { it.sent },
            failedCount = allResults.count { !it.sent },
            results = allResults,
        ))
    }

    override suspend fun recalculateBillingDemands(
        command: RecalculateBillingCommand,
        adminId: String
    ): RecalculateBillingResponse {
        val startDt = command.startDt
        val endDt = command.endDt
        val now = LocalDateTime.now()

        // 1. Scope by bzoffiCd if provided
        // officeCustCds: 이 영업소에 물리적으로 속한 custCd 집합 (처리 단위 결정용)
        val officeCustCds: List<String>? = command.bzoffiCd?.let { bzoffiCd ->
            custCustomRepository.findCustCdsByFrgnAcctYn(false, bzoffiCd) +
                custCustomRepository.findCustCdsByFrgnAcctYn(true, bzoffiCd)
        }
        if (officeCustCds != null && officeCustCds.isEmpty()) {
            return RecalculateBillingResponse(0, 0, 0)
        }

        // aggScopeCustCds: 이 영업소가 '소유'한 빌링그룹의 전체 구성원(타 영업소 부속 포함)
        // 통합발행 그룹이 여러 영업소에 걸쳐 있어도 대표가 이 영업소에 있으면 전체를 집계해야 함
        val aggScopeCustCds: List<String>? = if (officeCustCds != null) {
            val officeSet = officeCustCds.toSet()
            val officeRprsBillingInfoMap = custCustomRepository.findRprsBillingInfoByCustCds(officeCustCds)
            val ownedBillingKeys = officeCustCds
                .map { custCd ->
                    val info = officeRprsBillingInfoMap[custCd]
                    if (info?.rprsAcctBillCombPublYn == true) info.rprsCustCd else custCd
                }
                .filter { billingKey -> billingKey in officeSet }  // 대표가 이 영업소에 있는 그룹만
                .distinct()
            ownedBillingKeys.flatMap { billingKey ->
                custCustomRepository.findConstituentCustCds(billingKey)  // 타 영업소 부속 포함
            }.distinct()
        } else null

        // 2. Get CLCD_Y summaries from req-service (aggScopeCustCds: 통합발행 부속 전체 포함)
        val rawSummaries = reqServicePort.getClosedDemandSummary(startDt, endDt, aggScopeCustCds)

        // 3. Exclude customers belonging to branch_bcd='100' departments
        val branch100DeptCds = baseServicePort.getDeptCdsByBranchBcd("100")
        val branch100CustCds = if (branch100DeptCds.isNotEmpty()) {
            custCustomRepository.findCustCdsByBzoffiCds(branch100DeptCds)
        } else emptySet()
        val filteredSummaries = if (branch100CustCds.isNotEmpty()) {
            rawSummaries.filter { it.custCd !in branch100CustCds }
        } else rawSummaries

        // 4. Apply rprsAcctBillCombPublYn mapping → target map
        // demand_charge는 supval+addtax로 파생 (SAP wrbtr/wmwst 기준과 통일)
        data class TargetAmounts(
            val stndPrice: BigDecimal,
            val supval: BigDecimal,
            val addtax: BigDecimal
        )

        val custCdList = filteredSummaries.map { it.custCd }.distinct()
        val rprsBillingInfoMap = custCustomRepository.findRprsBillingInfoByCustCds(custCdList)

        val targetMap: Map<Triple<String, String, String?>, TargetAmounts> = filteredSummaries
            .groupBy { summary ->
                val info = rprsBillingInfoMap[summary.custCd]
                val billingKey = if (info?.rprsAcctBillCombPublYn == true) info.rprsCustCd else summary.custCd
                val demandType = if (summary.tstReqDivCd == "RQDV_PR") "30" else "10"
                Triple(billingKey, demandType, summary.crcyCd)
            }
            .mapValues { (_, summaries) ->
                TargetAmounts(
                    stndPrice = summaries.sumOf { it.stndPrice },
                    supval = summaries.sumOf { it.supval },
                    addtax = summaries.sumOf { it.addtax }
                )
            }

        // 5. Get current modifiable demands (slstmtNo IS NULL)
        // officeCustCds를 사용해 이 영업소의 대표 demand만 처리
        val allCurrentDemands = demandRepository.findModifiableByMonth(startDt, endDt)
        val scopedCurrentDemands = if (officeCustCds != null) {
            val scopeSet = officeCustCds.toSet()
            allCurrentDemands.filter { it.custCd in scopeSet }
        } else allCurrentDemands

        val currentMap = scopedCurrentDemands.associateBy {
            Triple(it.custCd, it.demandType, it.crcyCd)
        }

        // 6. Delta
        val allKeys = (targetMap.keys + currentMap.keys).distinct()
        var insertedCount = 0
        var updatedCount = 0
        var deletedCount = 0

        for (key in allKeys) {
            val target = targetMap[key]
            val current = currentMap[key]

            when {
                target != null && current == null -> {
                    // INSERT: new demand + ledger + history
                    val billingKey = key.first
                    val demandType = key.second
                    val crcyCd = key.third

                    val cust = custCustomRepository.findByCustCd(billingKey)
                    val sapCustCd = cust?.sapCustCd
                    // demand_charge는 항상 supval+addtax로 파생 (SAP wrbtr/wmwst 기준과 통일)
                    val demandCharge = target.supval + target.addtax
                    val dscntRate = Demand.dscntRateOf(target.stndPrice, demandCharge)

                    val demand = Demand(
                        demandId = null,
                        demandDt = endDt,
                        demandStartDt = startDt,
                        demandEndDt = endDt,
                        custCd = billingKey,
                        stndPrice = target.stndPrice,
                        supval = target.supval,
                        addtax = target.addtax,
                        demandCharge = demandCharge,
                        dscntRate = dscntRate,
                        sapCustCd = sapCustCd,
                        demandCreatorEmpNo = adminId,
                        creator = adminId,
                        createDtime = now,
                        updater = adminId,
                        updateDtime = now,
                        billPublYn = cust?.billPublYn ?: false,
                        crcyCd = crcyCd,
                        demandType = demandType
                    )
                    demand.setAsNew()

                    val ledger = CollectionLedger.createForDemand(
                        custCd = billingKey,
                        demandDt = endDt,
                        demandCharge = demandCharge,
                        creator = adminId
                    )
                    val savedLedger = collectionLedgerRepository.save(ledger)
                    collectionLedgerHstRepository.save(CollectionLedgerHst.of(savedLedger, "HST_C", "청구수가 재마감", adminId, now))
                    demand.assignColledgerId(savedLedger.colledgerId!!)
                    val savedDemand = demandRepository.save(demand)

                    demandHstRepository.save(buildDemandHst(savedDemand, "HST_C", "청구수가 재마감", adminId, now))
                    insertedCount++
                }

                target == null && current != null -> {
                    // DELETE: history + ledger + demand
                    val demand = demandRepository.findById(current.demandId) ?: continue

                    demandHstRepository.save(buildDemandHst(demand, "HST_D", "청구수가 재마감", adminId, now))

                    current.colledgerId?.let { colledgerId ->
                        collectionLedgerRepository.findById(colledgerId)?.let { ledger ->
                            collectionLedgerHstRepository.save(CollectionLedgerHst.of(ledger, "HST_D", "청구수가 재마감", adminId, now))
                            collectionLedgerRepository.delete(ledger)
                        }
                    }

                    demandRepository.delete(demand)
                    deletedCount++
                }

                target != null && current != null -> {
                    // UPDATE if amounts differ
                    val amountsUnchanged = target.supval.compareTo(current.supval) == 0 &&
                        target.addtax.compareTo(current.addtax) == 0
                    if (amountsUnchanged) continue

                    val demand = demandRepository.findById(current.demandId) ?: continue
                    demand.recalculateCharges(target.supval, target.addtax, adminId)
                    val savedDemand = demandRepository.save(demand)

                    current.colledgerId?.let { colledgerId ->
                        collectionLedgerRepository.findById(colledgerId)?.let { ledger ->
                            ledger.updateCollection(
                                colbillDt = ledger.colbillDt,
                                colbillAmt = target.supval + target.addtax,  // demand_charge = supval+addtax 파생
                                colbillItemNm = ledger.colbillItemNm,
                                colbillItemDtl = ledger.colbillItemDtl,
                                updater = adminId
                            )
                            collectionLedgerRepository.save(ledger)
                            collectionLedgerHstRepository.save(CollectionLedgerHst.of(ledger, "HST_M", "청구수가 재마감", adminId, now))
                        }
                    }

                    demandHstRepository.save(buildDemandHst(savedDemand, "HST_C", "청구수가 재마감", adminId, now))
                    updatedCount++
                }
            }
        }

        return RecalculateBillingResponse(insertedCount, updatedCount, deletedCount)
    }

    private fun buildDemandHst(demand: Demand, hstCd: String, hstMemo: String, worker: String, workDtime: LocalDateTime): DemandHst {
        return DemandHst(
            hstCd = hstCd,
            hstMemo = hstMemo,
            worker = worker,
            workDtime = workDtime,
            demandId = demand.demandId!!,
            demandDt = demand.demandDt,
            custCd = demand.custCd,
            demandStartDt = demand.demandStartDt,
            demandEndDt = demand.demandEndDt,
            stndPrice = demand.stndPrice,
            supval = demand.supval,
            demandCharge = demand.demandCharge,
            addtax = demand.addtax,
            dscntRate = demand.dscntRate,
            demandCreateDtime = demand.demandCreateDtime,
            demandCreatorEmpNo = demand.demandCreatorEmpNo,
            insurePrice = demand.insurePrice,
            invcOutputDtime = demand.invcOutputDtime,
            invcOutputEmpno = demand.invcOutputEmpno,
            slstmtNo = demand.slstmtNo,
            slstmtSendDt = demand.slstmtSendDt,
            slstmtSendEmpNo = demand.slstmtSendEmpNo,
            demandMemo = demand.demandMemo,
            sapCustCd = demand.sapCustCd,
            billPublYn = demand.billPublYn,
            invcRecpEmailAddr = demand.invcRecpEmailAddr,
            creator = demand.creator,
            createDtime = demand.createDtime,
            updater = demand.updater,
            updateDtime = demand.updateDtime,
            colledgerId = demand.colledgerId,
            crcyCd = demand.crcyCd,
            frgnCrcyAmt = demand.frgnCrcyAmt,
            demandType = demand.demandType,
        )
    }

    override suspend fun updateDemandMemo(
        demandId: String,
        command: UpdateDemandMemoCommand,
        adminId: String
    ): UpdateDemandMemoResponse {
        val demand = demandRepository.findById(demandId)
            ?: throw UserDefinedException("DEMAND_NOT_FOUND", "청구 건을 찾을 수 없습니다.")

        demand.updateMemo(command.demandMemo, adminId)
        val savedDemand = demandRepository.save(demand)

        demandHstRepository.save(DemandHst(
            hstCd = "HST_M",
            hstMemo = "청구 메모 수정",
            worker = adminId,
            workDtime = LocalDateTime.now(),
            demandId = savedDemand.demandId!!,
            demandDt = savedDemand.demandDt,
            custCd = savedDemand.custCd,
            demandStartDt = savedDemand.demandStartDt,
            demandEndDt = savedDemand.demandEndDt,
            stndPrice = savedDemand.stndPrice,
            supval = savedDemand.supval,
            demandCharge = savedDemand.demandCharge,
            addtax = savedDemand.addtax,
            dscntRate = savedDemand.dscntRate,
            demandCreateDtime = savedDemand.demandCreateDtime,
            demandCreatorEmpNo = savedDemand.demandCreatorEmpNo,
            insurePrice = savedDemand.insurePrice,
            invcOutputDtime = savedDemand.invcOutputDtime,
            invcOutputEmpno = savedDemand.invcOutputEmpno,
            slstmtNo = savedDemand.slstmtNo,
            slstmtSendDt = savedDemand.slstmtSendDt,
            slstmtSendEmpNo = savedDemand.slstmtSendEmpNo,
            demandMemo = savedDemand.demandMemo,
            sapCustCd = savedDemand.sapCustCd,
            billPublYn = savedDemand.billPublYn,
            invcRecpEmailAddr = savedDemand.invcRecpEmailAddr,
            creator = savedDemand.creator,
            createDtime = savedDemand.createDtime,
            updater = savedDemand.updater,
            updateDtime = savedDemand.updateDtime,
            colledgerId = savedDemand.colledgerId,
            crcyCd = savedDemand.crcyCd,
            frgnCrcyAmt = savedDemand.frgnCrcyAmt,
            demandType = savedDemand.demandType,
        ))

        return UpdateDemandMemoResponse(
            demandId = savedDemand.demandId!!,
            demandMemo = savedDemand.demandMemo
        )
    }
}
