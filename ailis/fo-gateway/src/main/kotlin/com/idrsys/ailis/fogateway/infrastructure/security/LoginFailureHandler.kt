package com.idrsys.ailis.fogateway.infrastructure.security

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.fogateway.domain.enums.LoginErrCode
import com.idrsys.ailis.fogateway.infrastructure.config.JwtCookieProvider
import com.idrsys.ailis.fogateway.infrastructure.dto.AuthResult
import com.idrsys.web.exception.UserDefinedException
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.core.AuthenticationException
import org.springframework.security.web.server.WebFilterExchange
import org.springframework.security.web.server.authentication.ServerAuthenticationFailureHandler
import org.springframework.stereotype.Component
import reactor.core.publisher.Mono
import java.nio.charset.StandardCharsets

@Component
class LoginFailureHandler(private val jwtProvider: JwtCookieProvider, private val mapper: ObjectMapper) :
    ServerAuthenticationFailureHandler {
    private val log = KotlinLogging.logger {}

    override fun onAuthenticationFailure(
        webFilterExchange: WebFilterExchange,
        failed: AuthenticationException
    ): Mono<Void> {
        log.error { "Login failed!!! ${failed.toString()}" }

        // open val에 대해서는 type 검사 후 다시 접근 시 타입 보장이 안되기 때문에 smart casting이 적용되지 않음.
        // let을 사용해 failed.cause를 it으로 빼낸 다음 접근하거나 별도 변수에 할당 후 접근하면 smart casting 적용 됨.
        val body = failed.cause?.let {
            log.error { "Login failed!!! ${it.toString()}" }
            when {
                it is UserDefinedException -> {
                    AuthResult(
                        isSuccLogin = false,
                        reason = it.errorCode,
                        msg = it.message ?: "",
                        timeLeftToken = 0L
                    )
                }

                else -> {
                    AuthResult(
                        isSuccLogin = false,
                        reason = LoginErrCode.UNKNOWN_ERR.code,
                        msg = LoginErrCode.UNKNOWN_ERR.msg,
                        timeLeftToken = 0L
                    )
                }
            }
        }

        return webFilterExchange.exchange.response.let {
            it.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR)
            it.headers.contentType = MediaType.APPLICATION_JSON

            val dataBuffer = it.bufferFactory()
                .wrap(mapper.writeValueAsString(body).toByteArray(StandardCharsets.UTF_8))
            it.writeWith(Mono.just(dataBuffer))
        }
    }
}
