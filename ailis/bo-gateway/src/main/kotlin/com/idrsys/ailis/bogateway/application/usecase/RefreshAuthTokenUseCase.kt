package com.idrsys.ailis.bogateway.application.usecase

import com.idrsys.web.jwt.JwtProvider
import io.jsonwebtoken.Claims

interface RefreshAuthTokenUseCase {
    fun refreshAuthToken(empId: String, refreshToken: String?, function: () -> Claims): JwtProvider.Tokens
    fun saveNewToken(tokens: JwtProvider.Tokens)
}
