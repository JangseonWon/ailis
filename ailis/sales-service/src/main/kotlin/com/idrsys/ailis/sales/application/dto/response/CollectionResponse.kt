package com.idrsys.ailis.sales.application.dto.response

import com.idrsys.ailis.sales.domain.model.BankDeposit
import com.idrsys.ailis.sales.domain.model.CardPayment
import com.idrsys.ailis.sales.domain.model.CollectionBill
import com.idrsys.ailis.sales.domain.model.CollectionLedger
import com.idrsys.web.excel.ExcelColumn
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime


data class CollectionBillListResponse(
   val colbillId: String?,
   val custCd: String,
   val frgnAcctYn: Boolean = false,
   val colbillDt: LocalDate,
   val payMethodCd: String,
   val payMethodNm: String? = null,
   val payAmt: BigDecimal,
   val cardPayId: String? = null,
   val bankDepositId: String? = null,
   val cardCompCd: String? = null,
   val cardCompNm: String? = null,
   val cardApprNo: String? = null,
   val cardNo: String? = null,
   val cardBillNo: String? = null,
   val instlMonth: String? = null,
   val accountYear: String? = null,
   val surecpSlstmtNo: String? = null,
   val salesSlstmtNo: String? = null,
   val advreceYn: Boolean = false,
   val closingCd: String? = null,
   val colledgerId: String? = null,
   val sendYn: Boolean = false,
   val sapCustCd: String? = null,
    val bzoffiCd: String? = null,
    val custNm: String? = null,
    val bizrno: String? = null,
    val accountNo: String? = null,
    val remark: String? = null,
   val tradeNo: String? = null,
    val payDivCd: String? = null,
    val crcyCd: String? = null,
    val detailCnt: Int = 0,
)
/**
 * Collection Bill Response DTO
 */
data class CollectionBillResponse(
    val colbillId: String,
    val custCd: String,
    val custNm: String? = null,
    val branchNm: String? = null,
    val colbillDt: LocalDate,
    val payMethodCd: String,
    val payAmt: BigDecimal,
    val sendYn: Boolean,
    val cardPayId: String? = null,
    val bankDepositId: String? = null,
    val colledgerId: String? = null,
    val registered: Boolean = true
) {
    companion object {
        fun from(bill: CollectionBill, colledgerId: String? = null): CollectionBillResponse {
            return CollectionBillResponse(
                colbillId = bill.colbillId!!,
                custCd = bill.custCd,
                colbillDt = bill.colbillDt,
                payMethodCd = bill.payMethodCd,
                payAmt = bill.payAmt,
                sendYn = bill.sendYn,
                cardPayId = bill.cardPayId,
                bankDepositId = bill.bankDepositId,
                colledgerId = colledgerId
            )
        }
    }
}

/**
 * Delete Collection Bill Response DTO
 */
data class DeleteCollectionBillResponse(
    val colbillId: String,
    val deleted: Boolean
)

/**
 * Send Collection Response DTO
 */
data class SendCollectionResponse(
    val sentCount: Int,
    val results: List<SendCollectionResult>
)

data class SendCollectionResult(
    val colbillId: String,
    val sent: Boolean,
    val message: String
)

data class CollectionSendProgress(
    val current: Int,
    val total: Int,
    val done: Boolean,
    val colbillId: String? = null,
    val custNm: String? = null,
    val message: String? = null,
    val sentCount: Int? = null,
    val failedCount: Int? = null,
    val results: List<SendCollectionResult>? = null,
)

/**
 * Split Collection Response DTO
 */
data class SplitCollectionResponse(
    val cardPayId: String? = null,
    val bankDepositId: String? = null,
    val totalPayAmt: BigDecimal,
    val splitCount: Int,
    val colbills: List<CollectionBillResponse>
)

/**
 * Collection Ledger Response DTO
 */
data class CollectionLedgerResponse(
    val custCd: String,
    val custNm: String? = null,
    val bizrno: String? = null,
    val transactions: List<CollectionLedgerTransaction>,
    val totalDemandAmt: BigDecimal,
    val totalCollectionAmt: BigDecimal,
    val arBalance: BigDecimal
)

data class CollectionLedgerTransaction(
    val colledgerId: String,
    val custCd: String,
    val custNm: String? = null,
    val isRprs: Boolean = false,
    val colbillDt: LocalDate,
    val division: String,
    val colbillItemNm: String? = null,
    val colbillAmt: BigDecimal,
    val demandAmt: BigDecimal,
    val collectAmt: BigDecimal,
    val balance: BigDecimal,
    val advreceYn: Boolean = false
)

data class CollectionLedgerExcelRow(
    @ExcelColumn("기준일자") val colbillDt: String,
    @ExcelColumn("고객코드") val custCd: String,
    @ExcelColumn("고객명") val custNm: String?,
    @ExcelColumn("대표/부속") val isRprs: String,
    @ExcelColumn("청구/수금") val division: String,
    @ExcelColumn("구분") val divisionType: String,
    @ExcelColumn("청구액") val colbillAmt: BigDecimal,
    @ExcelColumn("입금액") val collectAmt: BigDecimal,
    @ExcelColumn("잔고") val balance: BigDecimal?,
    @ExcelColumn("수금항목명") val colbillItemNm: String? = null,
)

/**
 * Collection Allocation Response DTO (수금→청구 가상 할당, 조회 전용)
 *
 * colbill detail 테이블 없이 쿼리 시점 FIFO 매칭으로 계산됨.
 * 저장하지 않으며 매 조회마다 재계산됨.
 */
data class CollectionAllocationResponse(
    val billingKey: String,               // 대표 거래처 코드
    val custNm: String? = null,
    val totalDemandCharge: BigDecimal,    // 그룹 누적 청구수가
    val totalCollected: BigDecimal,       // 그룹 누적 수금액
    val arBalance: BigDecimal,            // 미수 잔액 = totalDemandCharge - totalCollected (> 0 미수, < 0 초과수금)
    val advanceAmt: BigDecimal,           // 선수금 = 아직 매칭되지 않은 초과 수금 (= max(0, totalCollected - totalDemandCharge))
    val allocations: List<AllocationLine>
)

/**
 * FIFO 할당 결과 — demand 1건당 1행
 */
data class AllocationLine(
    val demandId: String,
    val demandDt: LocalDate,
    val demandStartDt: LocalDate,
    val demandEndDt: LocalDate,
    val demandCharge: BigDecimal,         // 해당 demand의 청구수가
    val allocatedAmt: BigDecimal,         // 이 demand에 할당된 수금 합계
    val remainingAmt: BigDecimal,         // 미수 = demandCharge - allocatedAmt
    val payments: List<PaymentAllocation>
)

/**
 * 특정 demand에 할당된 수금 단건
 */
data class PaymentAllocation(
    val colbillId: String,
    val custCd: String,
    val colbillDt: LocalDate,
    val totalPayAmt: BigDecimal,          // 이 colbill의 총 결제금액
    val allocatedAmt: BigDecimal          // 이 demand에 할당된 금액 (partial 가능)
)

/**
 * Collection Bill Detail Response DTO (수금상세 조회)
 *
 * Per-customer breakdown of a single colbill.
 * cust_cd may be the 대표 itself or any 부속거래처 in the same billing group.
 */
data class CollectionBillDetailResponse(
    val colbillDetailId: String,
    val colbillId: String,
    val custCd: String,
    val custNm: String? = null,
    val payAmt: java.math.BigDecimal,
    val remark: String? = null,
    val isRprs: Boolean = false,
)

/**
 * Card Payment Response DTO
 */
data class CardPaymentResponse(
    val cardPayId: String,
    val regYn: Boolean,
    val payDivCd: String,
    val shopId: String,
    val tradeNo: String,
    val cardBillNo: String? = null,
    val cardCompCd: String? = null,
    val cardCompNm: String? = null,
    val cardNo: String? = null,
    val instlMonth: String? = null,
    val payAmt: BigDecimal,
    val payDt: String,
    val payTime: String? = null,
    val cardApprNo: String? = null,
    val outamt: BigDecimal
) {
    companion object {
        fun from(cardPayment: CardPayment): CardPaymentResponse {
            return CardPaymentResponse(
                cardPayId = cardPayment.cardPayId,
                regYn = cardPayment.regYn,
                payDivCd = cardPayment.payDivCd,
                shopId = cardPayment.shopId,
                tradeNo = cardPayment.tradeNo,
                cardBillNo = cardPayment.cardBillNo,
                cardCompCd = cardPayment.cardCompCd,
                cardCompNm = cardPayment.cardCompNm,
                cardNo = cardPayment.cardNo,
                instlMonth = cardPayment.instlMonth,
                payAmt = cardPayment.payAmt,
                payDt = cardPayment.payDt,
                payTime = cardPayment.payTime,
                cardApprNo = cardPayment.cardApprNo,
                outamt = cardPayment.outamt
            )
        }
    }
}

/**
 * Bank Deposit Response DTO
 */
data class BankDepositResponse(
    val bankDepositId: String,
    val regYn: Boolean,
    val accountNo: String? = null,
    val accountYear: String? = null,
    val surecpSlstmtNo: String? = null,
    val depositDt: LocalDate,
    val depositAmt: BigDecimal,
    val outamt: BigDecimal? = null,
    val crcyCd: String? = null,
    val crcyNm: String? = null,
    val remark: String? = null
) {
    companion object {
        fun from(bankDeposit: BankDeposit): BankDepositResponse {
            return BankDepositResponse(
                bankDepositId = bankDeposit.bankDepositId,
                regYn = bankDeposit.regYn,
                accountNo = bankDeposit.accountNo,
                accountYear = bankDeposit.accountYear,
                surecpSlstmtNo = bankDeposit.surecpSlstmtNo,
                depositDt = bankDeposit.depositDt,
                depositAmt = bankDeposit.depositAmt,
                outamt = bankDeposit.outamt,
                crcyCd = bankDeposit.crcyCd,
                remark = bankDeposit.remark
            )
        }
    }
}
