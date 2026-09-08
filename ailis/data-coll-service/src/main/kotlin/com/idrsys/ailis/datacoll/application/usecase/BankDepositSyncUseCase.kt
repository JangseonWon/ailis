package com.idrsys.ailis.datacoll.application.usecase

import com.idrsys.ailis.datacoll.application.dto.bankdeposit.BankInfoDto
import com.idrsys.ailis.datacoll.domain.model.bankdeposit.BankDepositInfo
import com.idrsys.ailis.datacoll.domain.model.bankdeposit.BankDepositSaveCommand

interface BankDepositSyncUseCase {

    /** [Reader-Pre] base-service BzVal BANKINFO에서 은행 계좌 목록 조회 */
    suspend fun readBankList(): List<BankInfoDto>

    /** [Reader] sales-service → SAP ZFI_IF_RE_020 호출, 전체 입금 내역 반환 */
    suspend fun readBankDeposits(
        startDt: String,
        endDt: String,
        bankList: List<BankInfoDto>
    ): List<BankDepositInfo>

    /** [Processor] BankDepositInfo → BankDepositSaveCommand 변환 (파싱 실패 시 null → skip) */
    fun processBankDeposit(item: BankDepositInfo): BankDepositSaveCommand?

    /** [Writer] sales-service 배치 저장 API 호출 */
    suspend fun writeBankDeposits(chunk: List<BankDepositSaveCommand>)
}
