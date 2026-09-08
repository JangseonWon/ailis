package com.idrsys.ailis.sales.application.dto.request.collection

import java.math.BigDecimal
import java.time.LocalDate

/**
 * Per-customer detail line for colbill split distribution (수금 분배 상세).
 * cust_cd may be the 대표 itself or any 부속거래처 in the same billing group.
 */
data class CollectionDetailInfo(
    val custCd: String,
    val payAmt: BigDecimal,
    val remark: String? = null,
)

/**
 * Register Collection Command
 *
 * Command to register payment (card or bank deposit)
 */
data class RegisterCollectionCommand(
    val custCd: String,
    val colbillDt: LocalDate,
    val payMethodCd: String,
    val payAmt: BigDecimal,
    val cardPayId: String? = null,
    val cardApprNo: String? = null,
    val cardNo: String? = null,
    val cardBillNo: String? = null,
    val instlMonth: String?= null,
    val bankDepositId: String? = null,
    val accountYear: String? = null,
    val closingCd: String,
    val cardCompNm: String? = null,
    val cardCompCd: String? = null,
    val surecpSlstmtNo: String? = null,
    val advreceYn: Boolean = false,
    val remark: String? = null,
    /** Optional per-customer split. Null/empty = master custCd owns the full amount (단일거래처). */
    val details: List<CollectionDetailInfo>? = null,
)

data class UpdateCollectionCommand(
    val custCd: String = "",
    val colbillDt: LocalDate = LocalDate.now(),
    val payMethodCd: String = "",
    val payAmt: BigDecimal = BigDecimal.ZERO,
    val cardPayId: String? = null,
    val cardApprNo: String? = null,
    val cardNo: String? = null,
    val cardBillNo: String? = null,
    val instlMonth: String? = null,
    val bankDepositId: String? = null,
    val accountYear: String? = null,
    val surecpSlstmtNo: String? = null,
    val advreceYn: Boolean = false,
    val closingCd: String? = "",
    val remark: String? = null,
    val cardCompCd: String? = null,
    val cardCompNm: String? = null,
    /** Optional per-customer split. Null/empty = master custCd owns the full amount. */
    val details: List<CollectionDetailInfo>? = null,
)

data class UpdateClosingRequest(
    val closingCd: String
)
/**
 * Register Split Payment Command
 *
 * Command to split one payment across multiple customers
 */
data class RegisterSplitPaymentCommand(
    val cardPayId: String? = null,
    val bankDepositId: String? = null,
    val splits: List<SplitPaymentInfo>
)

data class SplitPaymentInfo(
    val custCd: String,
    val payAmt: BigDecimal,
    val colbillDt: LocalDate
)

/**
 * Send Collection to ERP Command
 */
data class SendCollectionToErpCommand(
    val colbillIds: List<String>,
    val stcd2: String? = null,    // 사업자등록번호
    val bankl: String? = null,    // 은행번호 (bzval BANKINFO itemVal03)
    val bankn: String? = null,    // 계좌번호 (BankDeposit.accountNo)
)
