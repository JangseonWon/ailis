package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.request.sms.SmsSendRequest
import com.idrsys.ailis.base.application.usecase.SmsUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/inner/sms")
@Tag(name = "SmsController", description = "SMS 내부 Controller")
class SmsController(
    private val smsUseCase: SmsUseCase
) {

    @PostMapping("/send")
    @Operation(summary = "sendSms", description = "KT CommunIS를 통한 SMS 발송")
    suspend fun sendSms(@RequestBody request: SmsSendRequest) {
        smsUseCase.sendSms(request)
    }
}
