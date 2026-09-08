package com.idrsys.ailis.bogateway.adapter.web

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.bogateway.infrastructure.config.AppConfig
import com.idrsys.ailis.bogateway.infrastructure.dto.AuthenticationAdmin
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.reactive.awaitSingle
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.server.ServerRequest
import org.springframework.web.reactive.function.server.ServerResponse
import org.springframework.web.reactive.function.server.bodyValueAndAwait

@Component
class SupersetServiceHandler(
    private val webClientBuilder: WebClient.Builder,
    private val supersetEndpoint: AppConfig.SupersetEndpoint,
    private val objMapper: ObjectMapper
) {
    private val log = KotlinLogging.logger {}

    private val client = webClientBuilder.baseUrl(supersetEndpoint.url).build()

    suspend fun crGuestToken(request: ServerRequest, authUser: AuthenticationAdmin): ServerResponse {
        val dashboardId = request.queryParam("dashboardId")
            .orElseThrow { IllegalArgumentException("dashboardId is required") }

        // 1. Login하여 Access Token 가져오기
        val loginResponse = client.post()
            .uri("/api/v1/security/login")
            .bodyValue(
                mapOf(
                    "username" to supersetEndpoint.admin["username"],
                    "password" to supersetEndpoint.admin["password"],
                    "provider" to "db"
                )
            )
            .retrieve()
            .bodyToMono(Map::class.java)
            .awaitSingle() as Map<*, *>

        val accessToken = loginResponse["access_token"] as String

        // 2. CSRF Token과 Session Cookie 가져오기
        val (csrfToken, sessionCookie) = client.get()
            .uri("/api/v1/security/csrf_token/")
            .header("Authorization", "Bearer $accessToken")
            .exchangeToMono { response ->
                // Session Cookie 찾기
                val cookies = response.headers().asHttpHeaders().getOrEmpty("Set-Cookie")
                val sessionCookie = cookies
                    .map { it.split(";").first().trim() }  // "session=value" 부분만 추출
                    .find { it.startsWith("session=") }  // session 쿠키 찾기
                    ?: throw IllegalStateException("Session cookie not found in CSRF response")

                response.bodyToMono(Map::class.java).map { body ->
                    val csrfResult = (body as Map<*, *>)["result"] as String
                    csrfResult to sessionCookie
                }
            }
            .awaitSingle()

        // 3. Guest Token 요청
        val guestTokenResponse = client.post()
            .uri("/api/v1/security/guest_token/")
            .header("Authorization", "Bearer $accessToken")
            .header("X-CSRFToken", csrfToken)
            .header("Cookie", sessionCookie)
            .header("Referer", supersetEndpoint.url)
            .bodyValue(
                mapOf(
                    "user" to mapOf(
                        "username" to supersetEndpoint.user["username"],
                        "first_name" to supersetEndpoint.user["firstname"],
                        "last_name" to supersetEndpoint.user["lastname"],
                    ),
                    "resources" to listOf(
                        mapOf(
                            "type" to "dashboard",
                            "id" to dashboardId
                        )
                    ),
                    "rls" to emptyList<Any>()
                )
            )
            .retrieve()
            .bodyToMono(Map::class.java)
            .awaitSingle() as Map<*, *>

        val guestToken = guestTokenResponse["token"] as String

        return ServerResponse.ok().bodyValueAndAwait(mapOf("token" to guestToken))
    }
}
