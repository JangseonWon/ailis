package com.idrsys.security.domain.usecase

import com.idrsys.security.domain.LinkSectCd
import com.idrsys.security.dto.KakaoUserInfo
import reactor.core.publisher.Mono

interface SnsAuthUseCase<T> {
    val snsName: String

    fun getAccessToken(authCode: String, state: String? ?= null): Mono<Map<String, String>>

    fun getUserInfo(accessToken: String): Mono<T>
}
