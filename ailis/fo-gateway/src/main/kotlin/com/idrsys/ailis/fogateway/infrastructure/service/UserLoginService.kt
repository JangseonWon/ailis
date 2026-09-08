package com.idrsys.ailis.fogateway.infrastructure.service

import com.idrsys.ailis.fogateway.adapter.external.SalesServiceClient
import com.idrsys.ailis.fogateway.infrastructure.dto.AuthenticationUser
import com.idrsys.ailis.fogateway.infrastructure.dto.LoginUserDetails
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.reactor.mono
import org.springframework.security.core.userdetails.ReactiveUserDetailsService
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Service
import reactor.core.publisher.Mono

@Service
class UserLoginService(private val salesServiceClient: SalesServiceClient) : ReactiveUserDetailsService {
    private val log = KotlinLogging.logger {}

    override fun findByUsername(username: String): Mono<UserDetails> = mono {
        val userDetails = salesServiceClient.findByUsername(username)

        LoginUserDetails(
            authUser = AuthenticationUser(
                userId = userDetails.userId,
                custCd = userDetails.custCd,
                custNm = userDetails.custNm ?: "",
                loginNm = userDetails.loginNm ?: "",
                roleCodes = userDetails.roleCodes,
                authorities = userDetails.authorities,
                frgnAcctYn = userDetails.frgnAcctYn,
                natnCd = userDetails.natnCd,
                useLangCd = userDetails.useLangCd,
                crcyCd = userDetails.crcyCd,
                spcmPickupMethodCd = userDetails.spcmPickupMethodCd,
                reqPossTstLimitYn = userDetails.reqPossTstLimitYn,
                excelReqProcCd = userDetails.excelReqProcCd,
            ),
            passwd = userDetails.passwd,
            loginFailNum = userDetails.loginFailNum,
            enabled = userDetails.enabled,
        )
    }
}
