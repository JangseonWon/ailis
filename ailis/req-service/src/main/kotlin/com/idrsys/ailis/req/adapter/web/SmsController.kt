package com.idrsys.ailis.req.adapter.web

import com.idrsys.ailis.req.application.dto.request.sms.SmsSendCommand
import com.idrsys.ailis.req.application.usecase.SmsUseCase
import com.idrsys.ailis.req.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/rbs/sms")
@Tag(name = "SmsController", description = "SMS 발송 Controller")
class SmsController(
    private val smsUseCase: SmsUseCase
) {

    @PostMapping("/send")
    @Operation(summary = "sendSms", description = "SMS 발송 (KT CommunIS 경유)")
    suspend fun sendSms(
        @RequestBody command: SmsSendCommand,
        @JwtAuthorization @Parameter(hidden = true) auth: AuthenticationAdmin
    ) {
        smsUseCase.sendSms(command.copy(creator = auth.adminId))
    }
}
