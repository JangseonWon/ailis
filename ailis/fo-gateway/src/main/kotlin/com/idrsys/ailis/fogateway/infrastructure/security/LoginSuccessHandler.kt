package com.idrsys.ailis.fogateway.infrastructure.security

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.fogateway.infrastructure.config.JwtCookieProvider
import com.idrsys.ailis.fogateway.infrastructure.dto.AuthResult
import com.idrsys.ailis.fogateway.infrastructure.dto.LoginUserDetails
import com.idrsys.event.kafka.producer.ReactiveEventProducer
import io.github.oshai.kotlinlogging.KotlinLogging
import io.jsonwebtoken.Jwts
import kotlinx.coroutines.reactor.awaitSingleOrNull
import kotlinx.coroutines.reactor.mono
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.core.Authentication
import org.springframework.security.web.server.WebFilterExchange
import org.springframework.security.web.server.authentication.ServerAuthenticationSuccessHandler
import org.springframework.stereotype.Component
import org.springframework.web.server.ServerWebExchange
import reactor.core.publisher.Mono
import java.nio.charset.StandardCharsets

@Component
class LoginSuccessHandler(
    private val jwtCookieProvider: JwtCookieProvider,
    private val mapper: ObjectMapper,
) : ServerAuthenticationSuccessHandler {
    private val log = KotlinLogging.logger {}

    companion object {
        private const val AJAXREQ_HEADER_NAME = "x-requested-with"
        private const val ROUTING_KEY = "login.admin.succeeded"
    }

    override fun onAuthenticationSuccess(
        webFilterExchange: WebFilterExchange,
        authentication: Authentication
    ): Mono<Void> = mono {
        val exchange: ServerWebExchange = webFilterExchange.exchange
        log.debug { "EmailLoginSuccess!!! - x-requested-with : ${exchange.request.headers[AJAXREQ_HEADER_NAME]?.first()}" }

        val loginUser = authentication.details as LoginUserDetails
        val tokens = jwtCookieProvider.createToken {
            val authUser = loginUser.authUser
            Jwts.claims().setSubject(authUser.userId).apply {
                this["userId"] = authUser.userId
                this["custCd"] = authUser.custCd
                this["roleCodes"] = authUser.roleCodes.joinToString(",")
                this["authorities"] = authUser.authorities.joinToString(",")
                this["frgnAcctYn"] = authUser.frgnAcctYn
            }
        }

        jwtCookieProvider.setAuthCookies(tokens, exchange.response)

        // TODO - 사용자 로그인 로그 처리 확인
//        val loginLog = AdminLoginLog(
//            adminId = loginUser.authAdmin.adminId,
//            accessIp = exchange.request.remoteAddress?.address?.hostAddress ?: "",
//            loginDtime = LocalDateTime.now()
//        )
//
//        try {
//            ReactiveEventProducer.coPubEvent(ROUTING_KEY, null, loginLog)
//            log.debug { "Admin login log published: ${loginLog}" }
//        } catch (error: Exception) {
//            log.warn { "Failed to publish login log: ${error.message}" }
//        }

        val body = AuthResult(
            isSuccLogin = true,
            reason = "",
            msg = "성공",
            timeLeftToken = (jwtCookieProvider.getExpiration(tokens.refreshToken).time - System.currentTimeMillis()) / 1000L,
            userId = loginUser.authUser.userId,
            custCd = loginUser.authUser.custCd,
            custNm = loginUser.authUser.custNm,
            loginNm = loginUser.authUser.loginNm,
            frgnAcctYn = loginUser.authUser.frgnAcctYn,
            natnCd = loginUser.authUser.natnCd,
            useLangCd = loginUser.authUser.useLangCd,
            crcyCd = loginUser.authUser.crcyCd,
            spcmPickupMethodCd = loginUser.authUser.spcmPickupMethodCd,
            reqPossTstLimitYn = loginUser.authUser.reqPossTstLimitYn,
            excelReqProcCd = loginUser.authUser.excelReqProcCd,
        )

        exchange.response.statusCode = HttpStatus.OK
        exchange.response.headers.contentType = MediaType.APPLICATION_JSON
        val dataBuffer = exchange.response.bufferFactory()
            .wrap(mapper.writeValueAsString(body).toByteArray(StandardCharsets.UTF_8))

        return@mono exchange.response.writeWith(Mono.just(dataBuffer)).awaitSingleOrNull()
    }
}
