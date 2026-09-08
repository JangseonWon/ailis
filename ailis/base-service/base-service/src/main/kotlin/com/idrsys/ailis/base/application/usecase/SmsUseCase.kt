package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.sms.SmsSendRequest

interface SmsUseCase {
    suspend fun sendSms(request: SmsSendRequest)
}
