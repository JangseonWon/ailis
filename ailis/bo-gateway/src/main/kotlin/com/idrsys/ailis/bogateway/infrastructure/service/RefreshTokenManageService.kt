package com.idrsys.ailis.bogateway.infrastructure.service

import com.idrsys.ailis.bogateway.adapter.external.RedisTokenRepository
import com.idrsys.web.jwt.JwtProvider.Tokens
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service

@Service
class RefreshTokenManageService(
    private val redisTokenRepository: RedisTokenRepository,
) {
    private val log = KotlinLogging.logger {}

    suspend fun refreshAuthToken(
        adminId: String,
        refreshToken: String,
        tokenCreator: () -> Tokens
    ): Tokens {
        log.debug { "토큰 갱신 시작 - adminId: $adminId" }
        return redisTokenRepository.refreshAuthToken(adminId, refreshToken, tokenCreator)
    }

    suspend fun saveNewToken(tokens: Tokens, refreshTokenValidTimeSeconds: Long) {
        redisTokenRepository.saveToken(tokens, refreshTokenValidTimeSeconds)
    }
}
