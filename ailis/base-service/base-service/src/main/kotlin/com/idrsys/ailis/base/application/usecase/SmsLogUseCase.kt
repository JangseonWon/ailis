package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.sms.SmsLogSearchParam
import com.idrsys.ailis.base.application.dto.response.SmsLogResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface SmsLogUseCase {
    suspend fun searchSmsLogs(param: SmsLogSearchParam, pageable: Pageable): Page<SmsLogResponse>

    suspend fun searchAllSmsLogs(param: SmsLogSearchParam): List<SmsLogResponse>
}
