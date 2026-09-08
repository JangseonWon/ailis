package com.idrsys.ailis.req.adapter.external

import com.idrsys.ailis.req.application.dto.request.limsFail.LimsFailRetryItem
import com.idrsys.ailis.req.application.dto.response.LimsRetryResult
import com.idrsys.ailis.req.application.required.external.DataCollServicePort
import com.idrsys.ailis.req.infrastructure.config.AppConfig
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import org.springframework.web.reactive.function.client.awaitBody

@Component
class DataCollServiceClient(
    webClientBuilder: WebClient.Builder,
    appConfig: AppConfig
) : DataCollServicePort {

    private val log = KotlinLogging.logger {}

    private val client: WebClient = run {
        val endPoint = appConfig.services.find { it.name == "datacoll-service" }?.endPoint
            ?: throw IllegalStateException("datacoll-service endpoint not found in configuration")
        webClientBuilder.baseUrl(endPoint).build()
    }

    override suspend fun retryLimsFail(items: List<LimsFailRetryItem>): LimsRetryResult {
        return try {
            client.post()
                .uri("/api/inner/lims/fail-retry")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(items)
                .retrieve()
                .awaitBody<LimsRetryResult>()
        } catch (e: WebClientResponseException) {
            log.error(e) { "LIMS 재전송 실패 [${e.statusCode}]: ${e.responseBodyAsString}" }
            LimsRetryResult(
                success = false,
                errorResponse = e.responseBodyAsString,
                httpStatus = e.statusCode.value()
            )
        } catch (e: Exception) {
            log.error(e) { "LIMS 재전송 오류" }
            LimsRetryResult(success = false, errorResponse = e.message, httpStatus = null)
        }
    }
}
