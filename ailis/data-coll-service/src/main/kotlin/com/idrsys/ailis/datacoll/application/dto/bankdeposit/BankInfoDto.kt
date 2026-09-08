package com.idrsys.ailis.datacoll.application.dto.bankdeposit

/**
 * base-service BzVal(cateCd=BANKINFO) 역직렬화용 DTO
 *
 * itemVal 필드 매핑 (BANKINFO 카테고리 기준):
 *   itemVal01 → bankn  (계좌번호, IT_712 BANKN)
 *   itemVal02 → bankNm (은행명)
 *   itemVal03 → bankl  (은행코드, IT_712 BANKL)
 */
data class BzValDto(
    val bzValId: String,
    val cateCd: String,
    val itemVal01: String?,
    val itemVal02: String?,
    val itemVal03: String?,
    val useYn: Boolean
)

data class BankInfoDto(
    val bankn: String,
    val bankNm: String?,
    val bankl: String
)

fun BzValDto.toBankInfo(): BankInfoDto? {
    val bankn = itemVal01?.takeIf { it.isNotBlank() } ?: return null
    val bankl = itemVal03?.takeIf { it.isNotBlank() } ?: return null
    return BankInfoDto(bankl = bankl, bankn = bankn, bankNm = itemVal02)
}
