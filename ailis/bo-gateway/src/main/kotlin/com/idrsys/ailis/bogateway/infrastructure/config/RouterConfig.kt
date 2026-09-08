package com.idrsys.ailis.bogateway.infrastructure.config

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.bogateway.adapter.web.AuthServiceHandler
import com.idrsys.ailis.bogateway.adapter.web.SupersetServiceHandler
import com.idrsys.ailis.bogateway.infrastructure.dto.AuthenticationAdmin
import com.idrsys.ailis.bogateway.infrastructure.dto.LoginAdmin
import com.idrsys.web.exception.ErrorMessage
import com.idrsys.web.exception.UserDefinedException
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.core.Authentication
import org.springframework.web.reactive.function.client.WebClientResponseException
import org.springframework.web.reactive.function.server.*

@Configuration
class RouterConfig(private val authServiceHandler: AuthServiceHandler, private val supersetServiceHandler: SupersetServiceHandler) {
    private val log = KotlinLogging.logger {}

    @Bean
    fun route(mapper: ObjectMapper) = coRouter {
        accept(MediaType.APPLICATION_JSON).nest {
            "/api/auth".nest {
                GET("/account/me") { request ->
                    requestHandlerWithAuth(request, authServiceHandler::whoami)
                }
                POST("/token/refresh") { request ->
                    requestHandlerWithAuth(request, authServiceHandler::tokenRefresh)
                }
                GET("/token/timeleft", authServiceHandler::tokenTimeleft)
                POST("/logout", authServiceHandler::authLogout)
            }

            "/api/superset".nest {
                POST("/token") { request ->
                    requestHandlerWithAuth(request, supersetServiceHandler::crGuestToken)
                }
            }
        }

        onError<BadCredentialsException> { throwable, _ ->
            log.error { throwable.stackTraceToString() }
            ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValueAndAwait(
                ErrorMessage(
                    "",
                    "",
                    throwable.message
                )
            )
        }

        onError<IllegalArgumentException> { throwable, _ ->
            log.error { throwable.stackTraceToString() }
            ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .bodyValueAndAwait(ErrorMessage("InvalidParameter", throwable.message))
        }

        onError<IllegalStateException> { throwable, _ ->
            log.error { throwable.stackTraceToString() }
            ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .bodyValueAndAwait(ErrorMessage("InvalidState", throwable.message))
        }

        onError<UserDefinedException> { throwable, _ ->
            log.error { throwable.stackTraceToString() }
            val err = ErrorMessage(
                (throwable as UserDefinedException).errorCode,
                "ERROR",
                throwable.message
            )
            ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValueAndAwait(err)
        }

        onError<WebClientResponseException> { throwable, _ ->
            log.error { throwable.stackTraceToString() }

            val responseEx = throwable as WebClientResponseException
            val err = if (HttpStatus.FORBIDDEN.isSameCodeAs(responseEx.statusCode))
                ErrorMessage("ACCESS_DENIED", "ERROR", "접근 권한이 없습니다.")
            else {
                val respErr = mapper.readValue(
                    throwable.responseBodyAsString,
                    object : TypeReference<Map<String, String>>() {})
                ErrorMessage(
                    respErr["errCode"] ?: "",
                    respErr["errType"] ?: "API_ERROR",
                    respErr["message"] ?: ""
                )
            }
            ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValueAndAwait(err)
        }

        onError<Exception> { throwable, _ ->
            log.error { "예상하지 못한 예외 발생 : ${throwable.stackTraceToString()}" }
            val err = ErrorMessage("ERROR", "처리 중 오류가 발생했습니다.")
            ServerResponse.status(HttpStatus.INTERNAL_SERVER_ERROR).bodyValueAndAwait(err)
        }

    }

    private suspend fun requestHandlerWithAuth(request: ServerRequest, reqHandler: suspend (ServerRequest, AuthenticationAdmin) -> ServerResponse): ServerResponse {
        val authentication =
            request.awaitPrincipal() as? Authentication ?: throw IllegalStateException("Login 후 사용하십시오.")
        return if (authentication.isAuthenticated) {
            val authUser = authentication.details as LoginAdmin
            reqHandler(request, authUser.authAdmin)
        } else {
            throw IllegalStateException("Login 후 사용하십시오.")
        }
    }
}
