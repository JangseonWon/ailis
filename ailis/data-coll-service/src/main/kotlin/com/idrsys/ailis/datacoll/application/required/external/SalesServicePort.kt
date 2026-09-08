package com.idrsys.ailis.datacoll.application.required.external

import com.idrsys.ailis.datacoll.domain.model.bankdeposit.BankAccountRequest
import com.idrsys.ailis.datacoll.domain.model.bankdeposit.BankDepositInfo
import com.idrsys.ailis.datacoll.domain.model.bankdeposit.BankDepositSaveCommand
import com.idrsys.ailis.datacoll.domain.model.exrt.ExrtSaveCommand

/**
 * sales-service 내부 API Port
 *
 * 내부 시스템: sales-service
 */
interface SalesServicePort {
    /**
     * 환율 배치 데이터 저장
     *
     * Endpoint: POST /api/inner/custs/exrt/batch
     */
    suspend fun saveExrtBatch(commands: List<ExrtSaveCommand>)

    /**
     * SAP ZFI_IF_RE_020 호출 — 은행 입금 내역 조회
     *
     * Endpoint: POST /api/inner/bank-deposits/sap?startDt=&endDt=
     */
    suspend fun fetchBankDepositsFromSap(
        startDt: String,
        endDt: String,
        bankAccounts: List<BankAccountRequest>
    ): List<BankDepositInfo>

    /**
     * 은행 입금 내역 배치 저장
     *
     * Endpoint: POST /api/inner/bank-deposits/batch
     */
    suspend fun saveBankDepositBatch(commands: List<BankDepositSaveCommand>): Int

    /**
     * 거래처 코드 목록으로 거래처구분정보 맵 조회 (custCd, custNm, custDivCd)
     *
     * Endpoint: POST /api/inner/custs/custDivInfo
     * @return Map<custCd, CustDivInfo>
     */
    suspend fun getCustDivInfoMap(custCds: List<String>): Map<String, CustDivInfo>

    data class CustDivInfo(
        val custCd: String,
        val custNm: String?,
        val custDivCd: String?
    )
}
