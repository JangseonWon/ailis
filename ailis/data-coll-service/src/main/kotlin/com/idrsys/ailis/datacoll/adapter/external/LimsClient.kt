package com.idrsys.ailis.datacoll.adapter.external

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.datacoll.application.required.external.LimsPort
import com.idrsys.ailis.datacoll.domain.model.lims.LimsRequestDto
import com.idrsys.ailis.datacoll.infrastructure.config.AppConfig
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBodyOrNull
import reactor.core.publisher.Mono

/**
 * LIMS 외부 API Client
 *
 * Endpoint: PUT {lims.api.url}/requests
 */
@Component
class LimsClient(
    webClientBuilder: WebClient.Builder,
    limsConfig: AppConfig.LimsConfig,
    private val objectMapper: ObjectMapper
) : LimsPort {

    private val log = KotlinLogging.logger {}

    private val client = webClientBuilder.baseUrl(
        limsConfig.api.url.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("lims.api.url이 설정되지 않았습니다")
    ).build()

    override suspend fun sendRequests(requests: List<LimsRequestDto>) {
        if (requests.isEmpty()) {
            log.debug { "LIMS 전송 대상 없음" }
            return
        }

        //log.info { "LIMS 검사의뢰 전송 payload:\n${objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(requests)}" }
        //log.debug { "LIMS 검사의뢰 전송: ${requests.size}건" }

        client.put()
            .uri("/requests")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requests)
            .retrieve()
            .onStatus({ it.isError }) { response ->
                response.bodyToMono(String::class.java).defaultIfEmpty("").map { body ->
                    log.error { "LIMS 오류 응답 [${response.statusCode()}]: $body" }
                    org.springframework.web.reactive.function.client.WebClientResponseException.create(
                        response.statusCode().value(),
                        response.statusCode().toString(),
                        response.headers().asHttpHeaders(),
                        body.toByteArray(),
                        null
                    )
                }
            }
            .awaitBodyOrNull<Unit>()

        log.debug { "LIMS 검사의뢰 전송 완료: ${requests.size}건" }
    }
}
