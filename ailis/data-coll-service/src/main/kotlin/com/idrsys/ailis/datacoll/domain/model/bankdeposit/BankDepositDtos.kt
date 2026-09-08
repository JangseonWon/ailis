package com.idrsys.ailis.datacoll.domain.model.bankdeposit

import java.math.BigDecimal
import java.time.LocalDate

/**
 * sales-service POST /api/inner/bank-deposits/sap 응답 — IT_713 Row
 *
 * SAP 필드 매핑:
 *   BANKL  → bankl          (은행번호)
 *   BANKN  → bankn          (계좌번호)
 *   GJAHR  → accountYear    (회계연도)
 *   BELNR  → surecpSlstmtNo (가수금 전표번호)
 *   BUDAT  → depositDt      (입금일, yyyyMMdd)
 *   WRBTR  → depositAmt     (입금액)
 *   AVLAMT → outamt         (미정산금액)
 *   WAERS  → crcyCd         (통화)
 *   SGTXT  → remark         (적요)
 */
data class BankDepositInfo(
    val bankl: String?,
    val bankn: String?,
    val accountYear: String?,
    val surecpSlstmtNo: String?,
    val depositDt: String,
    val depositAmt: BigDecimal,
    val outamt: BigDecimal?,
    val crcyCd: String?,
    val remark: String?
)

/**
 * sales-service POST /api/inner/bank-deposits/batch 요청 Body
 */
data class BankDepositSaveCommand(
    val accountDivCd: String?,
    val accountNo: String?,
    val accountYear: String?,
    val surecpSlstmtNo: String?,
    val depositDt: LocalDate,
    val depositAmt: BigDecimal,
    val outamt: BigDecimal?,
    val crcyCd: String?,
    val remark: String?
)

/**
 * sales-service POST /api/inner/bank-deposits/sap 요청 Body — IT_712 Row
 */
data class BankAccountRequest(
    val bankl: String,
    val bankn: String
)
