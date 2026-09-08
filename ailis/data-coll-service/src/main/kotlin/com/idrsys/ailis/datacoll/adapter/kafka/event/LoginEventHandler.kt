package com.idrsys.ailis.datacoll.adapter.kafka.event

import com.fasterxml.jackson.databind.ObjectMapper
import com.idrsys.ailis.datacoll.application.dto.LoginLogFailCommand
import com.idrsys.ailis.datacoll.application.dto.LoginLogSuccessCommand
import com.idrsys.ailis.datacoll.application.usecase.LoginLogUseCase
import com.idrsys.event.vo.DomainEvent
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Component

@Component
class LoginEventHandler(private val loginLogUseCase: LoginLogUseCase, private val mapper: ObjectMapper) {
    private val log = KotlinLogging.logger { }

    suspend fun onAdminLoginSucceeded(ev: DomainEvent) {
        log.info { "Login Success: $ev" }
        val loginLogSuccess = mapper.readValue(ev.body, LoginLogSuccessCommand::class.java)
        loginLogUseCase.saveLoginLog(loginLogSuccess)
    }

    suspend fun onAdminLoginFailed(ev: DomainEvent) {
        log.info { "Login Failed: $ev" }
        val loginLogFail = mapper.readValue(ev.body, LoginLogFailCommand::class.java)
        loginLogUseCase.increaseFailureCount(loginLogFail)
    }
}
