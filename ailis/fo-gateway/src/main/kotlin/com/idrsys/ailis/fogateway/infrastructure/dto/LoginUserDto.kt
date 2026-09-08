package com.idrsys.ailis.fogateway.infrastructure.dto

import com.idrsys.web.resolver.dto.JwtAuthenticationUser
import io.jsonwebtoken.Claims
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails

data class LoginUserReq(
    val userId: String,
    val passwd: String
)

data class UserDetailsResponse(
    val userId: String,
    val custCd: String,
    val custNm: String? = null,
    val loginNm: String? = null,
    val passwd: String,
    val loginFailNum: Int,
    val roleCodes: List<String> = emptyList(),
    val authorities: List<String> = emptyList(),
    val enabled: Boolean,
    val frgnAcctYn: Boolean = false,
    val natnCd: String = "",
    val useLangCd: String = "",
    val crcyCd: String = "",
    val spcmPickupMethodCd: String = "",
    val reqPossTstLimitYn: Boolean = false,
    val excelReqProcCd: String = "ERPC_RV",
)

data class AuthenticationUser(
    val userId: String = "",
    val custCd: String = "",
    val custNm: String = "",
    val loginNm: String = "",
    val roleCodes: List<String> = emptyList(),
    val authorities: List<String> = emptyList(),
    val frgnAcctYn: Boolean = false,
    val natnCd: String = "",
    val useLangCd: String = "",
    val crcyCd: String = "",
    val spcmPickupMethodCd: String = "",
    val reqPossTstLimitYn: Boolean = false,
    val excelReqProcCd: String = "ERPC_RV",
) : JwtAuthenticationUser {
    override fun jwtAuthenticationUserByJwtClaims(claims: Claims): AuthenticationUser =
        this.copy(
            userId = claims["userId"]?.toString() ?: throw BadCredentialsException("로그인 사용자의 아이디가 유효하지 않습니다."),
            custCd = claims["custCd"]?.toString() ?: "",
            roleCodes = claims["roleCodes"]?.toString()?.split(",") ?: emptyList(),
            authorities = claims["authorities"]?.toString()?.split(",") ?: emptyList(),
            frgnAcctYn = claims["frgnAcctYn"]?.toString()?.toBoolean() ?: false
        )
}

data class LoginUserDetails(
    val authUser: AuthenticationUser,
    val passwd: String = "",
    val loginFailNum: Int = 0,
    val enabled: Boolean = true,
) : UserDetails {

    override fun getUsername() = authUser.userId.toString()

    override fun getPassword() = passwd

    override fun getAuthorities() = authUser.authorities.map { SimpleGrantedAuthority(it) }

    override fun isEnabled() = enabled

    override fun isCredentialsNonExpired() = true

    override fun isAccountNonExpired() = true

    override fun isAccountNonLocked() = true
}

data class AuthResult(
    val isSuccLogin: Boolean,
    val reason: String,
    val msg: String,
    val timeLeftToken: Long,
    val userId: String = "",
    val custCd: String = "",
    val custNm: String = "",
    val loginNm: String = "",
    val frgnAcctYn: Boolean = false,
    val natnCd: String = "",
    val useLangCd: String = "",
    val crcyCd: String = "",
    val spcmPickupMethodCd: String = "",
    val reqPossTstLimitYn: Boolean = false,
    val excelReqProcCd: String = "ERPC_RV",
)
