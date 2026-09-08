package com.idrsys.ailis.fotst.shared.vo

import com.idrsys.web.resolver.dto.JwtAuthenticationUser
import io.jsonwebtoken.Claims

data class AuthenticationAdmin(
    val userId: String = "",
    val custCd: String = "",
    val roleCodes: List<String> = emptyList(),
    val authorities: List<String> = emptyList(),
) : JwtAuthenticationUser {
    override fun jwtAuthenticationUserByJwtClaims(claims: Claims): JwtAuthenticationUser =
        this.copy(
            userId = claims["userId"]?.toString() ?: "",
            custCd = claims["custCd"]?.toString() ?: "",
            roleCodes = claims["roleCodes"]?.toString()?.split(",") ?: emptyList(),
            authorities = claims["authorities"]?.toString()?.split(",") ?: emptyList()
        )
}
