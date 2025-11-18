package com.idrsys.reactive.resolver

import com.idrsys.web.annotation.JwtAuthorization
import com.idrsys.web.jwt.JwtProvider
import com.idrsys.web.resolver.dto.JwtAuthenticationUser
import io.jsonwebtoken.Claims
import kotlinx.coroutines.reactor.mono
import org.slf4j.LoggerFactory
import org.springframework.core.MethodParameter
import org.springframework.http.server.reactive.ServerHttpRequest
import org.springframework.web.reactive.BindingContext
import org.springframework.web.reactive.result.method.HandlerMethodArgumentResolver
import org.springframework.web.server.ServerWebExchange
import reactor.core.publisher.Mono

class JwtAuthorizationArgumentResolver(
    private val jwtProvider: JwtProvider
) : HandlerMethodArgumentResolver {

    private val log = LoggerFactory.getLogger(JwtAuthorizationArgumentResolver::class.java)

    override fun supportsParameter(parameter: MethodParameter): Boolean {
        return parameter.hasParameterAnnotation(JwtAuthorization::class.java)
    }

    override fun resolveArgument(
        parameter: MethodParameter,
        bindingContext: BindingContext,
        exchange: ServerWebExchange
    ): Mono<Any> {
        return mono {
            log.debug("JwtAuthorizationArgumentResolver 동작!!")

            val requiredType = parameter.parameterType
            if (!JwtAuthenticationUser::class.java.isAssignableFrom(requiredType)) {
                throw IllegalArgumentException("Parameter type must be assignable from JwtAuthenticationUser")
            }

            val constructor = requiredType.getDeclaredConstructor()
            constructor.isAccessible = true

            val instance = constructor.newInstance()
            val method = requiredType.getMethod("jwtAuthenticationUserByJwtClaims", Claims::class.java)

            val token = getToken(exchange.request)
            val claims = jwtProvider.getClaim(token)

            method.invoke(instance, claims)
        }
    }

    private fun getToken(request: ServerHttpRequest): String {
        // 2024.08.31 - accessToken이 만료되어 refreshToken으로 재 발급된 경우, request에 재발급된 token을 Gateway 서비스에서 reissue-token 헤더에 담아줌.
        // reissue-token 헤더 있는지 확인 후 있으면 token validation 체크 및 AuthenticationUser를 reissue-token 헤더로 재처리한다.
        // reissue-token이 있으면 인증 토큰이 재발급된 경우이므로 accessToken보다 먼저 확인한다.
        // 2025.03.21 - reissue-token 헤더 제거. 새로 발급받은 accessToken, refreshToken을 request header에 cookie로 넣어주는 방식으로 변경

        // WebFlux에서 쿠키 값 체크
        val cookies = request.cookies
        if (cookies.isEmpty()) {
            throw IllegalStateException("인증 Token이 유효하지 않습니다. 재 로그인하시기 바랍니다.")
        }

        return cookies[JwtProvider.accessTokenKey]
            ?.firstOrNull()
            ?.value
            ?: throw IllegalStateException("인증 Token이 유효하지 않습니다. 재 로그인하시기 바랍니다.")
    }
}
