package com.idrsys.ailis.bogateway.adapter.web

import com.idrsys.ailis.bogateway.application.usecase.AdminUseCase
import com.idrsys.ailis.bogateway.infrastructure.config.JwtCookieProvider
import com.idrsys.ailis.bogateway.infrastructure.dto.AuthenticationAdmin
import com.idrsys.ailis.bogateway.infrastructure.service.RefreshTokenManageService
import com.idrsys.web.jwt.JwtProvider
import com.idrsys.web.jwt.JwtProvider.Tokens
import io.github.oshai.kotlinlogging.KotlinLogging
import io.jsonwebtoken.Jwts
import org.springframework.http.MediaType
import org.springframework.http.server.reactive.ServerHttpRequest
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.server.*

@Component
class AuthServiceHandler(private val adminUseCase: AdminUseCase, private val jwtCookieProvider: JwtCookieProvider, private val refreshTokenManageService: RefreshTokenManageService) {
    private val log = KotlinLogging.logger {}

    suspend fun whoami(request: ServerRequest, authUser: AuthenticationAdmin): ServerResponse =
        authUser.adminId.run {
                ServerResponse.ok().bodyValueAndAwait(
                    adminUseCase.getAdminInfo(this).copy(
                        authorities = authUser.authorities,
                        roleCodes = authUser.roleCodes
                    )
                )
            }

    suspend fun tokenRefresh(request: ServerRequest, authUser: AuthenticationAdmin): ServerResponse = resolveTokens(request.exchange().request).let { tokens ->
        val nwTokens = refreshTokenManageService.refreshAuthToken(authUser.adminId, tokens.refreshToken) {
            jwtCookieProvider.createToken {
                // AuthenticationAdmin 전체에는 email·권한 목록이 들어 있으므로 adminId만 남긴다.
                log.debug { "Creating token for member: adminId=${authUser.adminId}" }
                Jwts.claims().setSubject(authUser.adminId).apply {
                    this["adminId"] = authUser.adminId.toString()
                    this["email"] = authUser.email
                    this["userStat"] = authUser.userStat
                    this["roleCodes"] = authUser.roleCodes.joinToString(",")
                    this["authorities"] = authUser.authorities.joinToString(",")
                }
            }
        }

        jwtCookieProvider.setAuthCookies(nwTokens, request.exchange().response)

        val timeLeftSecond = (jwtCookieProvider.getExpiration(nwTokens.refreshToken).time - System.currentTimeMillis()) / 1000L
        ServerResponse.ok()
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValueAndAwait(timeLeftSecond)
    }

    suspend fun tokenTimeleft(request: ServerRequest): ServerResponse = resolveTokens(request.exchange().request).let { tokens ->
        val timeLeftSecond = (jwtCookieProvider.getExpiration(tokens.refreshToken).time - System.currentTimeMillis()) / 1000L

        ServerResponse.ok()
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValueAndAwait(timeLeftSecond)
    }

    suspend fun authLogout(request: ServerRequest): ServerResponse {
        jwtCookieProvider.clearAuthCookies(request.exchange().response)
        return ServerResponse.noContent().buildAndAwait()
    }

    private fun resolveTokens(request: ServerHttpRequest): Tokens {
        val accessToken = request.cookies[JwtProvider.accessTokenKey]?.firstOrNull()?.value ?: ""
        val refreshToken = request.cookies[JwtProvider.refreshTokenKey]?.firstOrNull()?.value ?: ""
        // 토큰 원문은 남기지 않는다. 쿠키 파싱 결과 확인이 목적이므로 존재 여부만 찍는다.
        log.debug { "Resolved Tokens - access present: ${accessToken.isNotEmpty()}, refresh present: ${refreshToken.isNotEmpty()}" }

        return Tokens(accessToken, refreshToken)
    }
}
