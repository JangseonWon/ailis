package com.idrsys.security.application

import com.idrsys.security.domain.LinkSectCd
import com.idrsys.security.domain.usecase.SnsAuthUseCase
import com.idrsys.security.dto.NaverUserInfo
import com.idrsys.security.dto.SnsOAuthProperty
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.MediaType
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.util.LinkedMultiValueMap
import org.springframework.util.MultiValueMap
import org.springframework.web.reactive.function.BodyInserters
import org.springframework.web.reactive.function.client.WebClient
import reactor.core.publisher.Mono

class NaverAuthService(
    private val webClient: WebClient,
    private val naverProps: SnsOAuthProperty,
) : SnsAuthUseCase<NaverUserInfo> {
    override val snsName: String
        get() = LinkSectCd.NAVER.getCodeName()

    override fun getAccessToken(
        authCode: String,
        state: String?
    ): Mono<Map<String, String>> {
        val client = webClient.mutate().baseUrl("https://nid.naver.com").build()

        val body: MultiValueMap<String, String> = LinkedMultiValueMap()
        body.add("grant_type", naverProps.grantType)
        body.add("client_id", naverProps.clientId)
        body.add("client_secret", naverProps.clientSecret)
        body.add("code", authCode)
        body.add("state", state)

        return client.post()
            .uri { it.path("/oauth2.0/token").build() }
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .body(BodyInserters.fromFormData(body))
            .retrieve()
            .bodyToMono(object : ParameterizedTypeReference<Map<String, String>>() {})
    }

    override fun getUserInfo(accessToken: String): Mono<NaverUserInfo> {
        val client = webClient.mutate().baseUrl("https://openapi.naver.com").build()
        return client.post()
            .uri { it.path("/v1/nid/me").build() }
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .header("Authorization", "Bearer ${accessToken}")
            .exchange()
            .switchIfEmpty(Mono.error(BadCredentialsException("FAIL::NAVER Login Failed")))
            .flatMap {
                it.bodyToMono(NaverUserInfo::class.java)
            }
    }
}
