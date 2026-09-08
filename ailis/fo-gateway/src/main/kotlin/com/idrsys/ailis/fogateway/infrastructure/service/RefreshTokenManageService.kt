package com.idrsys.ailis.fogateway.infrastructure.service

import com.idrsys.ailis.fogateway.adapter.external.RedisTokenRepository
import com.idrsys.web.jwt.JwtProvider.Tokens
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service

@Service
class RefreshTokenManageService(
    private val redisTokenRepository: RedisTokenRepository,
) {
    private val log = KotlinLogging.logger {}

    suspend fun refreshAuthToken(
        userId: String,
        refreshToken: String,
        tokenCreator: () -> Tokens
    ): Tokens {
        log.debug { "토큰 갱신 시작 - userId: $userId" }
        return redisTokenRepository.refreshAuthToken(userId, refreshToken, tokenCreator)
    }

    suspend fun saveNewToken(tokens: Tokens, refreshTokenValidTimeSeconds: Long) {
        redisTokenRepository.saveToken(tokens, refreshTokenValidTimeSeconds)
    }
}
