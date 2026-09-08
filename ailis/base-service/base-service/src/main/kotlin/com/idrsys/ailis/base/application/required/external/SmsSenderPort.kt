package com.idrsys.ailis.base.application.required.external

import com.idrsys.ailis.base.application.dto.request.sms.SmsSendMessage
import com.idrsys.ailis.base.application.dto.response.SmsSendResult

interface SmsSenderPort {
    suspend fun send(message: SmsSendMessage): SmsSendResult
}
