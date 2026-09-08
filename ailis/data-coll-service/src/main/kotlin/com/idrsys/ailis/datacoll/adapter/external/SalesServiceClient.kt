package com.idrsys.ailis.datacoll.adapter.external

import com.idrsys.ailis.datacoll.application.required.external.SalesServicePort
import com.idrsys.ailis.datacoll.domain.model.bankdeposit.BankAccountRequest
import com.idrsys.ailis.datacoll.domain.model.bankdeposit.BankDepositInfo
import com.idrsys.ailis.datacoll.domain.model.bankdeposit.BankDepositSaveCommand
import com.idrsys.ailis.datacoll.domain.model.exrt.ExrtSaveCommand
import com.idrsys.ailis.datacoll.infrastructure.config.AppConfig
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBodyOrNull
import org.springframework.web.reactive.function.client.awaitBody

/**
 * sales-service 내부 API Client
 *
 * Endpoint: POST /api/inner/custs/exrt/batch
 */
@Component
class SalesServiceClient(
    webClientBuilder: WebClient.Builder,
    serviceEndpointList: AppConfig.ServiceEndpointList
) : SalesServicePort {

    private val log = KotlinLogging.logger {}

    private val client = webClientBuilder.baseUrl(
        serviceEndpointList.services.find { it.name == "sales-service" }?.endPoint
            ?: throw IllegalStateException("sales-service endpoint가 설정되지 않았습니다")
    ).build()

    override suspend fun saveExrtBatch(commands: List<ExrtSaveCommand>) {
        log.debug { "sales-service 환율 배치 저장: ${commands.size}건" }

        client.post()
            .uri("/api/inner/custs/exrt/batch")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(commands)
            .retrieve()
            .awaitBodyOrNull<Unit>()

        log.debug { "sales-service 환율 배치 저장 완료" }
    }

    override suspend fun fetchBankDepositsFromSap(
        startDt: String,
        endDt: String,
        bankAccounts: List<BankAccountRequest>
    ): List<BankDepositInfo> {
        log.debug { "sales-service SAP 은행 입금 내역 조회: startDt=$startDt, endDt=$endDt, accounts=${bankAccounts.size}" }

        return client.post()
            .uri { it.path("/api/inner/bank-deposits/sap").queryParam("startDt", startDt).queryParam("endDt", endDt).build() }
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(bankAccounts)
            .retrieve()
            .awaitBody<List<BankDepositInfo>>()
    }

    override suspend fun saveBankDepositBatch(commands: List<BankDepositSaveCommand>): Int {
        log.debug { "sales-service 은행 입금 배치 저장: ${commands.size}건" }

        return client.post()
            .uri("/api/inner/bank-deposits/batch")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(commands)
            .retrieve()
            .awaitBody<Int>()
    }

    override suspend fun getCustDivInfoMap(custCds: List<String>): Map<String, SalesServicePort.CustDivInfo> {
        if (custCds.isEmpty()) return emptyMap()
        log.debug { "sales-service 거래처구분정보 조회: ${custCds.size}건" }

        val raw = client.post()
            .uri("/api/inner/custs/custDivInfo")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(custCds)
            .retrieve()
            .awaitBodyOrNull<Map<String, CustDivInfoResponse>>()

        return raw
            ?.mapValues { SalesServicePort.CustDivInfo(
                custCd = it.value.custCd,
                custNm = it.value.custNm,
                custDivCd = it.value.custDivCd
            ) }
            ?: emptyMap()
    }

    private data class CustDivInfoResponse(val custCd: String, val custNm: String?, val custDivCd: String?)
}
