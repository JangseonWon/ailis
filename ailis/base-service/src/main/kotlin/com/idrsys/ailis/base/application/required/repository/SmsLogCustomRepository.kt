package com.idrsys.ailis.base.application.required.repository

import com.idrsys.ailis.base.application.dto.request.sms.SmsLogSearchParam
import com.idrsys.ailis.base.application.dto.response.SmsLogResponse
import com.idrsys.ailis.base.domain.model.SmsLog
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface SmsLogCustomRepository {

    suspend fun save(smsLog: SmsLog): SmsLog

    suspend fun findBySearchParam(param: SmsLogSearchParam, pageable: Pageable): Page<SmsLogResponse>

    suspend fun findAllBySearchParam(param: SmsLogSearchParam): List<SmsLogResponse>
}
