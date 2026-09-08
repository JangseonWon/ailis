package com.idrsys.ailis.bogateway.infrastructure.dto

import com.idrsys.ailis.bogateway.domain.enums.UserStatEnum
import com.idrsys.web.resolver.dto.JwtAuthenticationUser
import io.jsonwebtoken.Claims
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails

data class UserDetailsResponse(
    val adminId: String,
    val email: String?,
    val passwd: String,
    val userStat: UserStatEnum,
    val loginFailNum: Int,
    val loginPossYn: Boolean,
    val roleCodes: List<String> = emptyList(),
    val authorities: List<String>,
    val enabled: Boolean
)

data class AuthenticationAdmin(
    val adminId: String = "",
    val email: String? = null,
    val userStat: UserStatEnum = UserStatEnum.ES_BT,
    val roleCodes: List<String> = emptyList(),
    val authorities: List<String> = emptyList(),
) : JwtAuthenticationUser {
    override fun jwtAuthenticationUserByJwtClaims(claims: Claims): AuthenticationAdmin =
        this.copy(
            adminId = claims["adminId"]?.toString() ?: throw BadCredentialsException("로그인 관리자의 아이디가 유효하지 않습니다."),
            email = claims["email"].toString(),
            userStat = UserStatEnum.valueOf(claims["userStat"]?.toString() ?: UserStatEnum.ES_BT.name),
            roleCodes = claims["roleCodes"]?.toString()?.split(",") ?: emptyList(),
            authorities = claims["authorities"]?.toString()?.split(",") ?: emptyList()
        )
}

data class LoginAdmin(
    val authAdmin: AuthenticationAdmin,
    val passwd: String = "",
    val loginFailNum: Int = 0,
    val loginPossYn: Boolean = false,
) : UserDetails {

    override fun getUsername() = authAdmin.adminId.toString()

    override fun getPassword() = passwd

    override fun getAuthorities() = authAdmin.authorities.map { SimpleGrantedAuthority(it) }

    override fun isEnabled() = true

    override fun isCredentialsNonExpired() = true

    override fun isAccountNonExpired() = true

    override fun isAccountNonLocked() = true

    val userStat: UserStatEnum
        get() = authAdmin.userStat
}

data class AuthResult(
    val isSuccLogin: Boolean,
    val reason: String,
    val msg: String,
    val timeLeftToken: Long
)
