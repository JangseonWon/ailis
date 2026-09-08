package com.idrsys.ailis.exgateway.adapter.external

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.idrsys.ailis.exgateway.application.dto.inner.*
import com.idrsys.ailis.exgateway.application.required.external.BaseServicePort
import com.idrsys.ailis.exgateway.application.required.external.SalesServicePort
import com.idrsys.ailis.exgateway.infrastructure.config.AppConfig
import com.idrsys.ailis.exgateway.shared.exception.ConflictException
import com.idrsys.ailis.exgateway.shared.exception.ExternalServiceException
import com.idrsys.ailis.exgateway.shared.exception.NotFoundException
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactor.awaitSingleOrNull
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody
import org.springframework.web.reactive.function.client.awaitBodyOrNull
import reactor.core.publisher.Mono

private val logger = KotlinLogging.logger {}

/**
 * Sales Service Client - WebClient 기반 실제 구현
 */
@Component
class SalesServiceClient(
    webClientBuilder: WebClient.Builder,
    appConfig: AppConfig,
    private val baseServicePort: BaseServicePort,
) : SalesServicePort {

    private val objectMapper = jacksonObjectMapper()

    private val client = webClientBuilder
        .baseUrl(appConfig.services.find { it.name == "sales-service" }?.endPoint ?: "")
        .build()

    private fun handleError(response: org.springframework.web.reactive.function.client.ClientResponse): Mono<Throwable> {
        return response.bodyToMono(String::class.java).flatMap { errorBody ->
            val message = parseErrorMessage(errorBody)
            Mono.error(ExternalServiceException(HttpStatus.valueOf(response.statusCode().value()), message))
        }
    }

    private fun parseErrorMessage(errorBody: String): String {
        return try {
            val node: JsonNode = objectMapper.readTree(errorBody)
            node.get("detail")?.asText()
                ?: node.get("message")?.asText()
                ?: node.get("error")?.asText()
                ?: errorBody
        } catch (e: Exception) {
            errorBody.takeIf { it.isNotBlank() } ?: "External service error"
        }
    }

    override suspend fun searchServices(param: InnerServiceSearchParam): List<InnerServiceResponse> {
        return client.post()
            .uri("/api/inner/custs/tst-cd-mpgs/search")
            .bodyValue(param)
            .retrieve()
            .onStatus({ it.isError }, ::handleError)
            .awaitBody<List<InnerServiceResponse>>()
    }

    override suspend fun getTstCdByCustTstCd(
        custCd: String,
        custTstCd: String
    ): SalesCustTstCdResponse? {
        return client.get()
            .uri { uriBuilder ->
                uriBuilder.path("/api/inner/cust-tst-cds")
                    .queryParam("custCd", custCd)
                    .queryParam("custTstCd", custTstCd)
                    .build()
            }
            .exchangeToMono { response ->
                when {
                    response.statusCode() == HttpStatus.NOT_FOUND -> response.releaseBody().then(Mono.empty())
                    response.statusCode().isError -> handleError(response).flatMap { Mono.error(it) }
                    else -> response.bodyToMono(SalesCustTstCdResponse::class.java)
                        .filter { !it.tstCd.isNullOrBlank() && !it.custTstCd.isNullOrBlank() }
                }
            }
            .awaitSingleOrNull()
    }

    override suspend fun getCustDetail(custCd: String): CustResponse? {
        return client.get()
            .uri("/api/inner/custs/organization/$custCd")
            .exchangeToMono { response ->
                when {
                    response.statusCode() == HttpStatus.NOT_FOUND -> response.releaseBody().then(Mono.empty())
                    response.statusCode().isError -> handleError(response).flatMap { Mono.error(it) }
                    else -> response.bodyToMono(CustResponse::class.java)
                }
            }
            .awaitSingleOrNull()
    }

    override suspend fun getCustList(custCds: List<String>): List<SalesCustBasicResponse>? {
        if (custCds.isEmpty()) return emptyList()

        return client.get()
            .uri { uriBuilder ->
                uriBuilder.path("/api/inner/custs")
                    .queryParam("custCds", custCds)
                    .build()
            }
            .retrieve()
            .onStatus({ it.isError }, ::handleError)
            .awaitBody<List<SalesCustBasicResponse>>()
    }

    override suspend fun validateAuthKey(authKey: String): InnerAuthKeyValidateResponse? {
        logger.info { "Validating auth key with sales-service: ${authKey.take(8)}***" }

        return client.post()
            .uri("/api/inner/custs/auth-keys/validate")
            .bodyValue(InnerAuthKeyValidateRequest(authKey))
            .retrieve()
            .onStatus({ it.isError && it != HttpStatus.NOT_FOUND }, ::handleError)
            .awaitBodyOrNull<InnerAuthKeyValidateResponse>()
            .also {
                if (it != null) {
                    logger.info { "Auth key validation successful: custCd=${it.custCd}" }
                } else {
                    logger.warn { "Auth key validation failed: key not found" }
                }
            }
    }

    override suspend fun createOrganization(command: CustRegisterWrapper): CustResponse? {
        return client.put()
            .uri { it.path("/api/inner/custs").build() }
            .bodyValue(command)
            .retrieve()
            .onStatus({ it.isError }, ::handleError)
            .bodyToMono(CustResponse::class.java)
            .awaitSingle()
    }

    override suspend fun getOrganization(custCd: String): InnerOrganizationResponse {
        val command = client.get().uri { uriBuilder ->
            uriBuilder.path("/api/inner/custs/organization/$custCd").build() }
            .retrieve()
            .onStatus({ it.isError }, ::handleError)
            .awaitBody<CustResponse>()

        val branchName = command.bzoffiCd?.let {
            baseServicePort.findDepartmentById(it)?.deptNm
        }

        val response = InnerOrganizationResponse(
            serial = command.custCd,
            name = command.custNm,
            registrationNumber = command.bizrno,
            nursingNumber = command.careInstNo,
            branchCode = command.bzoffiCd,
            branchName = branchName,
            employeeId = command.gcAcctPicId,
            employeeName = command.gcAcctPicNm,
            employeePhone = command.gcAcctPicTelno,
            createAt = command.createDtime
        )

        return response
    }

    override suspend fun searchOrganizations(param: InnerOrganizationSearchParam): List<InnerOrganizationResponse> {
        return client.post()
            .uri("/api/inner/custs/organizations")
            .bodyValue(param)
            .retrieve()
            .onStatus({ it.isError }, ::handleError)
            .awaitBody<List<InnerOrganizationResponse>>()
    }

    override suspend fun deleteOrganization(labsOrganizationSerial: String) {
        client.delete()
            .uri("/api/inner/custs/{custCd}", labsOrganizationSerial)
            .retrieve()
            .onStatus({ it.isError }) { response ->
                response.bodyToMono(String::class.java).flatMap { errorBody ->
                    val status = response.statusCode()
                    val message = parseErrorMessage(errorBody)

                    if (status == HttpStatus.NOT_FOUND) {
                        Mono.error(NotFoundException())
                    }
                    else if (status == HttpStatus.CONFLICT) {
                        Mono.error(ConflictException())
                    }
                    else {
                        Mono.error(ExternalServiceException(HttpStatus.valueOf(status.value()), message))
                    }
                }
            }
            .toBodilessEntity()
            .awaitSingleOrNull()
    }
}
