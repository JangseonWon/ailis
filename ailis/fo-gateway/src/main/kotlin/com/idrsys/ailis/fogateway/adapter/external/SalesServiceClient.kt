package com.idrsys.ailis.fogateway.adapter.external

import com.idrsys.ailis.fogateway.domain.enums.LoginErrCode
import com.idrsys.ailis.fogateway.infrastructure.config.AppConfig
import com.idrsys.ailis.fogateway.infrastructure.dto.UserDetailsResponse
import com.idrsys.web.exception.UserDefinedException
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody
import reactor.core.publisher.Mono

@Component
class SalesServiceClient(
    webClientBuilder: WebClient.Builder, serviceEndpointList: AppConfig.ServiceEndpointList
) {
    private val client = webClientBuilder
        .baseUrl("${serviceEndpointList.services.find { it.name == "fo-sales-service" }?.endPoint ?: ""}")
        .build()

    suspend fun findByUsername(username: String): UserDetailsResponse =
        client.get()
            .uri { it.path("/api/inner/hp-login-users/authinfo").queryParam("username", username).build() }
            .retrieve()
            .onStatus({ it.isSameCodeAs(HttpStatus.NOT_FOUND) }) {
                Mono.error(UserDefinedException(LoginErrCode.UNKNOWN_ERR.code, LoginErrCode.UNKNOWN_ERR.msg))
            }
            .awaitBody<UserDetailsResponse>()
}
