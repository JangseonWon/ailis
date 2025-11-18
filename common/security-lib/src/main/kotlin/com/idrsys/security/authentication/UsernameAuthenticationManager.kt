package com.idrsys.security.authentication

import com.idrsys.security.domain.LoginErrCode
import com.idrsys.security.exception.AuthException
import org.slf4j.LoggerFactory
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.ReactiveAuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.ReactiveSecurityContextHolder
import org.springframework.security.core.userdetails.ReactiveUserDetailsService
import org.springframework.security.core.userdetails.UserDetails
import reactor.core.publisher.Mono

class UsernameAuthenticationManager(
    private val userDetailsService: ReactiveUserDetailsService,
    private val getValidUserDetails: (userDetail: UserDetails, authToken: UsernamePasswordAuthenticationToken) -> Mono<UserDetails>
) : ReactiveAuthenticationManager {
    private val log = LoggerFactory.getLogger(UsernameAuthenticationManager::class.java)

    override fun authenticate(authentication: Authentication): Mono<Authentication> {
        if (authentication.isAuthenticated) {
            return Mono.just(authentication)
        }
        return Mono.just(authentication)
            .switchIfEmpty(Mono.error(AuthException(LoginErrCode.INVALID_ID_ERR)))
            .cast(UsernamePasswordAuthenticationToken::class.java)
            .flatMap { authToken ->
                getUserDetail(authToken)
                    .flatMap {
                        getValidUserDetails(it, authToken)
                    }
            }
//            .filter { u: UserDetails -> passwordEncoder.matches(authentication.credentials as String, u.password) }   // 위에서 비밀번호 오류, ip 오류 등에 대한 체크로직을 수행하고 있기 때문에 filter 처리 제외
            .onErrorResume {
                Mono.error(BadCredentialsException("로그인 실패!!", it))
            }
            .map { loginMember ->
                val usernamePasswordAuthenticationToken = UsernamePasswordAuthenticationToken(authentication.principal, authentication.credentials, loginMember.authorities)
                usernamePasswordAuthenticationToken.details = loginMember
                usernamePasswordAuthenticationToken
            }
    }

    private fun getUserDetail(authenticationToken: UsernamePasswordAuthenticationToken): Mono<UserDetails> =
        userDetailsService.findByUsername(authenticationToken.name)

    companion object {
        const val PWD_WRONG_LIMIT = 5
    }
}
//
//interface AuthenticationValidator {
//    fun getValidUserDetails(userDetail: UserDetails, authToken: UsernamePasswordAuthenticationToken): Mono<LoginMember>
//}
