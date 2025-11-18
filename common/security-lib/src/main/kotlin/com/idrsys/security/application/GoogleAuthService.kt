package com.idrsys.security.application

import com.idrsys.security.domain.LinkSectCd
import com.idrsys.security.domain.usecase.SnsAuthUseCase
import com.idrsys.security.dto.GoogleUserInfo
import com.idrsys.security.dto.SnsOAuthProperty
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.MediaType
import org.springframework.util.LinkedMultiValueMap
import org.springframework.util.MultiValueMap
import org.springframework.web.reactive.function.BodyInserters
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.bodyToMono
import reactor.core.publisher.Mono

class GoogleAuthService(
    private val webClient: WebClient,
    private val googleProps: SnsOAuthProperty,
) : SnsAuthUseCase<GoogleUserInfo> {
    private val authClient = webClient.mutate().baseUrl("https://oauth2.googleapis.com").build()
    private val userClient = webClient.mutate().baseUrl("https://www.googleapis.com").build()

    override val snsName: String
        get() = LinkSectCd.GOOGLE.getCodeName()

    override fun getAccessToken(
        authCode: String,
        state: String?
    ): Mono<Map<String, String>> {
        val body: MultiValueMap<String, String> = LinkedMultiValueMap()
        body.add("grant_type", googleProps.grantType)
        body.add("client_id", googleProps.clientId)
        body.add("client_secret", googleProps.clientSecret)
        body.add("redirect_uri", googleProps.redirectUri)
        body.add("code", authCode)

        return authClient.post()
            .uri { it.path("/token").build() }
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .body(BodyInserters.fromFormData(body))
            .retrieve()
            .bodyToMono(object : ParameterizedTypeReference<Map<String, String>>() {})
    }

    override fun getUserInfo(accessToken: String): Mono<GoogleUserInfo> =
        userClient.get()
            .uri { it.path("/userinfo/v2/me").queryParam("access_token", accessToken).build() }
            .retrieve()
            .bodyToMono<GoogleUserInfo>()
}
