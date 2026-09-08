package com.idrsys.ailis.fotst.adapter.external

import com.idrsys.ailis.fotst.application.dto.response.external.SalesExcelConfigResponse
import com.idrsys.ailis.fotst.application.dto.response.external.SalesIfFieldInfoResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.SalesCustBasicResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.SalesCustChargeResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.SalesCustTstCdResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.SalesDirectAcctAutoCompleteResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.SalesPicResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.SalesValidateTstMappingResponse
import com.idrsys.ailis.fotst.application.required.external.SalesServicePort
import com.idrsys.ailis.fotst.infrastructure.config.AppConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.reactive.asFlow
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import org.springframework.web.reactive.function.client.awaitBody
import org.springframework.web.reactive.function.client.bodyToFlux
import java.time.LocalDate

@Component
class SalesServiceClient(
    webClientBuilder: WebClient.Builder,
    appConfig: AppConfig
) : SalesServicePort {

    private val client: WebClient

    init {
        val serviceEndpoint = appConfig.services.find { it.name == "fo-sales-service" }?.endPoint
            ?: throw IllegalStateException("fo-sales-service endpoint not found in configuration")
        client = webClientBuilder.baseUrl(serviceEndpoint).build()
    }

    override suspend fun getCustList(
        custCdNm: String?,
        bzoffiCd: String?,
        custCds: List<String>?
    ): List<SalesCustBasicResponse>? {
        return try {
            client.get()
                .uri { builder ->
                    builder.path("/api/inner/custs")
                        .apply {
                            if (!custCdNm.isNullOrBlank()) queryParam("custCdNm", custCdNm)
                            if (!bzoffiCd.isNullOrBlank()) queryParam("bzoffiCd", bzoffiCd)
                            if (!custCds.isNullOrEmpty()) queryParam("custCds", custCds)
                        }
                        .build()
                }
                .retrieve()
                .awaitBody<List<SalesCustBasicResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun getSalsPicList(
        empUserId: String?,
        empUserIds: List<String>?,
        custCds: List<String>?
    ): List<SalesPicResponse>? {
        return try {
            client.get()
                .uri { uriBuilder ->
                    val builder = uriBuilder.path("/api/inner/custs/sals-pics")
                    empUserId?.let { builder.queryParam("empUserId", it) }
                    empUserIds?.takeIf { it.isNotEmpty() }?.forEach { id ->
                        builder.queryParam("empUserIds", id)
                    }
                    custCds?.takeIf { it.isNotEmpty() }?.forEach { custCd ->
                        builder.queryParam("custCds", custCd)
                    }
                    builder.build()
                }
                .retrieve()
                .awaitBody<List<SalesPicResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun getSalsPicAutoCompleteList(
        empUserIdNm: String?,
    ): List<SalesPicResponse>? {
        return try {
            client.get()
                .uri { uriBuilder ->
                    val builder = uriBuilder.path("/api/inner/custs/sals-pics/auto-complete")
                    empUserIdNm?.let { builder.queryParam("empUserIdNm", it) }
                    builder.build()
                }
                .retrieve()
                .awaitBody<List<SalesPicResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun getDirectAcctAutoCompleteList(
        directAcctCdNm: String?
    ): List<SalesDirectAcctAutoCompleteResponse>? {
        if (directAcctCdNm.isNullOrBlank()) return emptyList()
        return try {
            client.get()
                .uri { uriBuilder ->
                    uriBuilder.path("/api/inner/custs/autoComplete/directAcctCdNm")
                        .queryParam("directAcctCdNm", directAcctCdNm)
                        .build()
                }
                .retrieve()
                .awaitBody<List<SalesDirectAcctAutoCompleteResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun getTstCdByCustTstCd(
        custCd: String,
        custTstCd: String
    ): SalesCustTstCdResponse? {
        return try {
            client.get()
                .uri { builder ->
                    builder.path("/api/inner/cust-tst-cds")
                        .queryParam("custCd", custCd)
                        .queryParam("custTstCd", custTstCd)
                        .build()
                }
                .retrieve()
                .awaitBody<SalesCustTstCdResponse>()
        } catch (ex: WebClientResponseException.NotFound) {
            null
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun getInterfaceConfig(custCd: String): SalesExcelConfigResponse {
        return client.get()
            .uri("/api/inner/custs/{custCd}/interface-config", custCd)
            .retrieve()
            .awaitBody<SalesExcelConfigResponse>()
    }

    override fun getExcelFields(custCd: String): Flow<SalesIfFieldInfoResponse> {
        return client.get()
            .uri("/api/inner/custs/{custCd}/excel-fields", custCd)
            .retrieve()
            .bodyToFlux<SalesIfFieldInfoResponse>()
            .asFlow()
    }

    override suspend fun validateCustTstMappings(
        custCd: String,
        tstCds: List<String>
    ): SalesValidateTstMappingResponse? {
        return try {
            client.post()
                .uri("/api/inner/cust-tst-cds/validate")
                .bodyValue(mapOf("custCd" to custCd, "tstCds" to tstCds))
                .retrieve()
                .awaitBody<SalesValidateTstMappingResponse>()
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun getCustPossTstItems(custCd: String): List<String>? {
        return try {
            client.get()
                .uri("/api/inner/custs/{custCd}/poss-tst-items", custCd)
                .retrieve()
                .awaitBody<List<String>>()
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun getCustCharges(
        custCds: List<String>,
        tstCds: List<String>,
        startDt: LocalDate,
        endDt: LocalDate
    ): List<SalesCustChargeResponse>? {
        if (custCds.isEmpty() || tstCds.isEmpty()) return emptyList()
        return try {
            client.get()
                .uri { uriBuilder ->
                    val builder = uriBuilder.path("/api/inner/custs/charges")
                    custCds.forEach { builder.queryParam("custCds", it) }
                    tstCds.forEach { builder.queryParam("tstCds", it) }
                    builder.queryParam("startDt", startDt)
                    builder.queryParam("endDt", endDt)
                    builder.build()
                }
                .retrieve()
                .awaitBody<List<SalesCustChargeResponse>>()
        } catch (ex: Exception) {
            emptyList()
        }
    }

    override suspend fun getCustTstCdsByInternalCodes(
        custCd: String,
        tstCds: List<String>
    ): List<SalesCustTstCdResponse>? {
        if (tstCds.isEmpty()) return emptyList()
        return try {
            client.get()
                .uri { uriBuilder ->
                    val builder = uriBuilder.path("/api/inner/cust-tst-cds/by-internal-tst-cds")
                        .queryParam("custCd", custCd)
                    tstCds.forEach { builder.queryParam("tstCds", it) }
                    builder.build()
                }
                .retrieve()
                .awaitBody<List<SalesCustTstCdResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun getLabsMappings(keyword: String?): List<SalesCustTstCdResponse> {
        return try {
            client.get()
                .uri { uriBuilder ->
                    val builder = uriBuilder.path("/api/inner/cust-tst-cds/labs-mappings")
                    keyword?.let { builder.queryParam("keyword", it) }
                    builder.build()
                }
                .retrieve()
                .awaitBody<List<SalesCustTstCdResponse>>()
        } catch (ex: Exception) {
            emptyList()
        }
    }
}
