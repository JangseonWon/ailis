package com.idrsys.ailis.req.application.service

import com.idrsys.ailis.req.application.dto.request.sms.SmsSendCommand
import com.idrsys.ailis.req.application.required.external.BaseServicePort
import com.idrsys.ailis.req.application.usecase.SmsUseCase
import org.springframework.stereotype.Service

@Service
class SmsService(
    private val baseServicePort: BaseServicePort
) : SmsUseCase {

    override suspend fun sendSms(command: SmsSendCommand) {
        baseServicePort.sendSms(command)
    }
}
