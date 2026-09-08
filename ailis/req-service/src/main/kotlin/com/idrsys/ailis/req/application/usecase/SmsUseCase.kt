package com.idrsys.ailis.req.application.usecase

import com.idrsys.ailis.req.application.dto.request.sms.SmsSendCommand

interface SmsUseCase {
    suspend fun sendSms(command: SmsSendCommand)
}
