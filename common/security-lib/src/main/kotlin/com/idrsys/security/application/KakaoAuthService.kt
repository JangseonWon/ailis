package com.idrsys.security.application

import com.idrsys.security.domain.LinkSectCd
import com.idrsys.security.domain.usecase.SnsAuthUseCase
import com.idrsys.security.dto.KakaoUserInfo
import com.idrsys.security.dto.SnsOAuthProperty
import org.springframework.core.ParameterizedTypeReference
import org.springframework.http.MediaType
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.util.LinkedMultiValueMap
import org.springframework.util.MultiValueMap
import org.springframework.web.reactive.function.BodyInserters
import org.springframework.web.reactive.function.client.WebClient
import reactor.core.publisher.Mono

class KakaoAuthService(
    private val webClient: WebClient,
    private val kakaoProps: SnsOAuthProperty,
) : SnsAuthUseCase<KakaoUserInfo> {
    override val snsName: String
        get() = LinkSectCd.KAKAO.getCodeName()

    // 카카오 Access Token 요청
    override fun getAccessToken(
        authCode: String,
        state: String?
    ): Mono<Map<String, String>> {
        val client = webClient.mutate().baseUrl("https://kauth.kakao.com").build()

        val body: MultiValueMap<String, String> = LinkedMultiValueMap()
        body.add("grant_type", kakaoProps.grantType)
        body.add("client_id", kakaoProps.clientId)
        body.add("redirect_uri", kakaoProps.redirectUri)
        body.add("code", authCode)
        if (kakaoProps.clientSecret.isNotBlank()) {
            body.add("client_secret", kakaoProps.clientSecret)
        }

        return client.post()
            .uri { it.path("/oauth/token").build() }
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .body(BodyInserters.fromFormData(body))
            .retrieve()
            .bodyToMono(object : ParameterizedTypeReference<Map<String, String>>() {})
    }

    // 카카오에서 사용자 정보 가져오기
    override fun getUserInfo(accessToken: String): Mono<KakaoUserInfo> {
        val client = webClient.mutate().baseUrl("https://kapi.kakao.com").build()
        return client.post()
            .uri { it.path("/v2/user/me").build() }
            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
            .header("Authorization", "Bearer ${accessToken}")
            .exchange()
            .switchIfEmpty(Mono.error(BadCredentialsException("FAIL::KAKAO Login Failed")))
            .flatMap {
                it.bodyToMono(KakaoUserInfo::class.java)
            }
    }
}
