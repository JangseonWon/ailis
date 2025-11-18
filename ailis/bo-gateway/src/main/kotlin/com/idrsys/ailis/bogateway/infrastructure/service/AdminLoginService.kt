package com.idrsys.ailis.bogateway.infrastructure.service

import com.idrsys.ailis.bogateway.adapter.external.BaseServiceClient
import com.idrsys.ailis.bogateway.infrastructure.dto.AuthenticationAdmin
import com.idrsys.ailis.bogateway.infrastructure.dto.LoginAdmin
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.reactor.mono
import org.springframework.security.core.userdetails.ReactiveUserDetailsService
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Service
import reactor.core.publisher.Mono

@Service
class AdminLoginService(private val baseServiceClient: BaseServiceClient) : ReactiveUserDetailsService {
    private val log = KotlinLogging.logger {}

    override fun findByUsername(username: String): Mono<UserDetails> = mono {
        val userDetails = baseServiceClient.findByUsername(username)

        LoginAdmin(
            authAdmin = AuthenticationAdmin(
                adminId = userDetails.adminId,
                email = userDetails.email,
                userStat = userDetails.userStat,
                roleCodes = userDetails.roleCodes,
                authorities = userDetails.authorities,
            ),
            passwd = userDetails.passwd,
            loginFailNum = userDetails.loginFailNum,
            loginPossYn = userDetails.loginPossYn
        )
    }
}
