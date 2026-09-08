package com.idrsys.ailis.datacoll.application.service

import com.idrsys.ailis.datacoll.adapter.external.BaseServiceClient
import com.idrsys.ailis.datacoll.application.dto.bankdeposit.BankInfoDto
import com.idrsys.ailis.datacoll.application.required.external.SalesServicePort
import com.idrsys.ailis.datacoll.application.usecase.BankDepositSyncUseCase
import com.idrsys.ailis.datacoll.domain.model.bankdeposit.BankAccountRequest
import com.idrsys.ailis.datacoll.domain.model.bankdeposit.BankDepositInfo
import com.idrsys.ailis.datacoll.domain.model.bankdeposit.BankDepositSaveCommand
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Service
class BankDepositSyncService(
    private val baseServiceClient: BaseServiceClient,
    private val salesServicePort: SalesServicePort
) : BankDepositSyncUseCase {

    private val log = KotlinLogging.logger {}
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd")

    override suspend fun readBankList(): List<BankInfoDto> {
        log.info { "은행 계좌 목록 조회 시작 (cateCd=BANKINFO)" }
        val bankList = baseServiceClient.getBankInfoList("BANKINFO")
        log.info { "은행 계좌 목록 조회 완료: ${bankList.size}건" }
        return bankList
    }

    override suspend fun readBankDeposits(
        startDt: String,
        endDt: String,
        bankList: List<BankInfoDto>
    ): List<BankDepositInfo> {
        if (bankList.isEmpty()) {
            log.warn { "조회할 은행 계좌가 없습니다." }
            return emptyList()
        }

        log.info { "SAP 은행 입금 내역 조회: startDt=$startDt, endDt=$endDt, accounts=${bankList.size}" }
        log.info { "SAP 은행 입금 내역 조회 계좌 목록: $bankList" }

        val bankAccounts = bankList.map { BankAccountRequest(bankl = it.bankl, bankn = it.bankn) }
        val results = salesServicePort.fetchBankDepositsFromSap(startDt, endDt, bankAccounts)

        log.info { "SAP 은행 입금 내역 조회 결과: $results" }
        log.info { "SAP 은행 입금 내역 조회 완료: ${results.size}건" }
        return results
    }

    override fun processBankDeposit(item: BankDepositInfo): BankDepositSaveCommand? {
        val depositDate = runCatching {
            LocalDate.parse(item.depositDt, dateFormatter)
        }.recoverCatching {
            LocalDate.parse(item.depositDt) // yyyy-MM-dd ISO 형식 fallback
        }.getOrElse {
            log.warn { "입금일 파싱 실패: depositDt=${item.depositDt}, surecpSlstmtNo=${item.surecpSlstmtNo}" }
            return null
        }

        return BankDepositSaveCommand(
            accountDivCd = item.bankl,
            accountNo = item.bankn,
            accountYear = item.accountYear,
            surecpSlstmtNo = item.surecpSlstmtNo,
            depositDt = depositDate,
            depositAmt = item.depositAmt,
            outamt = item.outamt,
            crcyCd = item.crcyCd?.let { if (it.startsWith("CRCY_")) it else "CRCY_$it" },
            remark = item.remark
        )
    }

    override suspend fun writeBankDeposits(chunk: List<BankDepositSaveCommand>) {
        if (chunk.isEmpty()) {
            log.info { "저장할 은행 입금 내역 없음 (빈 청크)" }
            return
        }
        val saved = salesServicePort.saveBankDepositBatch(chunk)
        log.info { "은행 입금 내역 저장 완료: 요청=${chunk.size}건, 신규저장=${saved}건" }
    }
}
