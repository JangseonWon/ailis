package com.idrsys.security.authentication

import com.idrsys.security.domain.LoginErrCode
import com.idrsys.security.domain.usecase.SnsAuthUseCase
import com.idrsys.security.exception.AuthException
import org.slf4j.LoggerFactory
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.ReactiveAuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.userdetails.UserDetails
import reactor.core.publisher.Mono

class SnsAuthenticationManager<T>(
    private val snsAuthService: SnsAuthUseCase<T>,
    private val snsUserToMember: (snsUserInfo: T) -> Mono<UserDetails>,
    private val getValidUserDetails: (userDetail: UserDetails, authentication: Authentication) -> Mono<UserDetails>,
) : ReactiveAuthenticationManager {
    private val log = LoggerFactory.getLogger(SnsAuthenticationManager::class.java)

    override fun authenticate(authentication: Authentication): Mono<Authentication> {
        if (authentication.isAuthenticated) {
            return Mono.just(authentication)
        }

        return buildUserDetails(authentication.principal as String, authentication.credentials as String)
            .switchIfEmpty(
                Mono.error(
                    AuthException(LoginErrCode.NO_SOCIAL_USER_ERR)
                )
            )
            .flatMap { loginMember ->
                getValidUserDetails(loginMember, authentication)
            }
            .onErrorResume {
                Mono.error(BadCredentialsException("로그인 실패!!", it))
            }
            .map { loginMember ->
                val usernamePasswordAuthenticationToken = UsernamePasswordAuthenticationToken(
                    authentication.principal,
                    authentication.credentials,
                    loginMember.authorities
                )
                usernamePasswordAuthenticationToken.details = loginMember
                usernamePasswordAuthenticationToken
            }
    }

    private fun buildUserDetails(authCode: String, state: String?): Mono<UserDetails> {
        return (
                // Kakao 인증 코드로 accessToken 요청
                snsAuthService.getAccessToken(authCode, state)
                    .switchIfEmpty(Mono.error(BadCredentialsException("FAIL::${snsAuthService.snsName} Login Failed")))
                    .flatMap {
                        val accessToken =
                            it["access_token"] ?: throw BadCredentialsException("FAIL::${snsAuthService.snsName} AccessToken is null!!")
                        // Kakao accessToken으로 kakao 사용자 정보 조회
                        snsAuthService.getUserInfo(accessToken)
                    }
                    .flatMap { userInfo ->
                        snsUserToMember(userInfo)
                    }
                )
    }
}
