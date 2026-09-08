package com.idrsys.ailis.fogateway.adapter.web

import com.idrsys.ailis.fogateway.application.usecase.UserUseCase
import com.idrsys.ailis.fogateway.infrastructure.config.JwtCookieProvider
import com.idrsys.ailis.fogateway.infrastructure.dto.AuthenticationUser
import com.idrsys.ailis.fogateway.infrastructure.service.RefreshTokenManageService
import com.idrsys.web.exception.ErrorMessage
import com.idrsys.web.jwt.JwtProvider
import io.github.oshai.kotlinlogging.KotlinLogging
import io.jsonwebtoken.Jwts
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.server.reactive.ServerHttpRequest
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.server.*

@Component
class AuthServiceHandler(
    private val userUseCase: UserUseCase,
    private val jwtCookieProvider: JwtCookieProvider,
    private val refreshTokenManageService: RefreshTokenManageService,
) {
    private val log = KotlinLogging.logger {}

    suspend fun whoami(request: ServerRequest, authUser: AuthenticationUser): ServerResponse =
        authUser.userId.run {
            ServerResponse.ok().bodyValueAndAwait(userUseCase.getUserInfo(this).copy(authorities = authUser.authorities))
        }

    suspend fun tokenRefresh(request: ServerRequest, authUser: AuthenticationUser): ServerResponse =
        resolveTokens(request.exchange().request).let { tokens ->
            val nwTokens = refreshTokenManageService.refreshAuthToken(authUser.userId, tokens.refreshToken) {
                jwtCookieProvider.createToken {
                    // AuthenticationUser 전체에는 고객코드·권한 목록이 들어 있으므로 userId만 남긴다.
                    log.debug { "Creating token for member: userId=${authUser.userId}" }
                    Jwts.claims().setSubject(authUser.userId).apply {
                        this["userId"] = authUser.userId
                        this["custCd"] = authUser.custCd
                        this["roleCodes"] = authUser.roleCodes.joinToString(",")
                        this["authorities"] = authUser.authorities.joinToString(",")
                        this["frgnAcctYn"] = authUser.frgnAcctYn
                    }
                }
            }
            jwtCookieProvider.setAuthCookies(nwTokens, request.exchange().response)
            val timeLeftSecond = (jwtCookieProvider.getExpiration(nwTokens.refreshToken).time - System.currentTimeMillis()) / 1000L
            ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValueAndAwait(timeLeftSecond)
        }

    suspend fun tokenTimeleft(request: ServerRequest): ServerResponse =
        resolveTokens(request.exchange().request).let { tokens ->
            // refreshToken이 없거나(비로그인) 손상/위조된 값이면 서버 에러(500)가 아니라 401로 응답한다.
            val expiration = try {
                jwtCookieProvider.getExpiration(tokens.refreshToken)
            } catch (e: Exception) {
                log.warn { "Invalid refresh token on timeleft check: ${e.message}" }
                return ServerResponse.status(HttpStatus.UNAUTHORIZED)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValueAndAwait(ErrorMessage("Unauthorized", "로그인이 필요합니다."))
            }
            val timeLeftSecond = (expiration.time - System.currentTimeMillis()) / 1000L
            ServerResponse.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValueAndAwait(timeLeftSecond)
        }

    suspend fun authLogout(request: ServerRequest): ServerResponse {
        jwtCookieProvider.clearAuthCookies(request.exchange().response)
        return ServerResponse.noContent().buildAndAwait()
    }

    private fun resolveTokens(request: ServerHttpRequest): JwtProvider.Tokens {
        val accessToken = request.cookies[JwtProvider.accessTokenKey]?.firstOrNull()?.value ?: ""
        val refreshToken = request.cookies[JwtProvider.refreshTokenKey]?.firstOrNull()?.value ?: ""
        // 토큰 원문은 남기지 않는다. 쿠키 파싱 결과 확인이 목적이므로 존재 여부만 찍는다.
        log.debug { "Resolved Tokens - access present: ${accessToken.isNotEmpty()}, refresh present: ${refreshToken.isNotEmpty()}" }
        return JwtProvider.Tokens(accessToken, refreshToken)
    }
}
