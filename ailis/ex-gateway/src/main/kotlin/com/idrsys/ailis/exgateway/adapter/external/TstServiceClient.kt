package com.idrsys.ailis.exgateway.adapter.external

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.idrsys.ailis.exgateway.application.dto.inner.*
import com.idrsys.ailis.exgateway.application.required.external.TstServicePort
import com.idrsys.ailis.exgateway.infrastructure.config.AppConfig
import com.idrsys.ailis.exgateway.shared.exception.ExternalServiceException
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.flow.Flow
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.*
import reactor.core.publisher.Mono

private val logger = KotlinLogging.logger {}

@Component
class TstServiceClient(
    webClientBuilder: WebClient.Builder,
    appConfig: AppConfig
): TstServicePort {
    private val objectMapper = jacksonObjectMapper()
    private val client: WebClient = run {
        val serviceEndpoint = appConfig.services.find { it.name == "tst-service" }?.endPoint
            ?: throw IllegalStateException("tst-service endpoint not found in configuration")
        webClientBuilder.baseUrl(serviceEndpoint).build()
    }

    private fun handleError(response: ClientResponse): Mono<Throwable> {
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

    override suspend fun findTstItem(tstCd: String): TestItemResponse? {
       return client.get()
            .uri { uriBuilder ->
                val builder = uriBuilder.path("/api/inner/bts/item/base/$tstCd")
                builder.build()
            }
            .retrieve()
            .onStatus({ it.is4xxClientError && it != HttpStatus.NOT_FOUND }, ::handleError)
            .onStatus({ it.is5xxServerError }, ::handleError)
            .awaitBodyOrNull<TestItemResponse>()
    }

    override suspend fun findRefItemByTstCd(tstCd: String): Flow<TestItemRefResponse>? {
        return client.get()
            .uri { uriBuilder ->
                val builder = uriBuilder.path("/api/inner/bts/ref-item")
                    .queryParam("tstCd", tstCd)
                builder.build()
            }
            .retrieve()
            .onStatus({ it.isError }, ::handleError)
            .bodyToFlow<TestItemRefResponse>()
    }

    override suspend fun findRefItemByRefItemCode(
        refItemCds: List<String>?
    ): List<TstServiceRefItemsResponse>? {
        if (refItemCds.isNullOrEmpty()) return emptyList()
        return client.get()
            .uri { uriBuilder ->
                uriBuilder.path("/api/inner/bbs/tst-ref")
                    .queryParam("cds", refItemCds.joinToString(","))
                    .build()
            }
            .retrieve()
            .onStatus({ it.isError }, ::handleError)
            .awaitBody<List<TstServiceRefItemsResponse>>()
    }

    override suspend fun findRefItemDetailByRefItemCode(
        refItemCds: List<String>?
    ): List<TestItemRefDetailItemsResponse>? {
        if (refItemCds.isNullOrEmpty()) return emptyList()
        return client.get()
            .uri { uriBuilder ->
                uriBuilder.path("/api/inner/bts/item/ref-items/detail")
                    .queryParam("cds", refItemCds.joinToString(","))
                    .build()
            }
            .retrieve()
            .onStatus({ it.isError }, ::handleError)
            .awaitBody<List<TestItemRefDetailItemsResponse>>()
    }

    override suspend fun findSpecimenByTstCd(tstCd: String): Flow<TestItemSpecimenListResponse> {
        return client.get()
            .uri { uriBuilder ->
                val builder = uriBuilder.path("/api/inner/bts/spcm")
                    .queryParam("tstCd", tstCd)
                builder.build()
            }
            .retrieve()
            .onStatus({ it.isError }, ::handleError)
            .bodyToFlow<TestItemSpecimenListResponse>()
    }

    override suspend fun getServiceBySerial(serviceSerial: String): InnerServiceResponse? {
        // 이 메서드는 외부 API가 아닌 로컬 스텁이나 다른 로직을 탈 수 있음.
        // 현재는 인터페이스에 정의되어 있으므로 null 반환 가능하게 유지
        return null
    }
}
