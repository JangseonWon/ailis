package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.sms.SmsLogSearchParam
import com.idrsys.ailis.base.application.dto.response.SmsLogResponse
import com.idrsys.ailis.base.application.required.repository.SmsLogCustomRepository
import com.idrsys.ailis.base.application.usecase.SmsLogUseCase
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional(readOnly = false)
class SmsLogService(
    private val smsLogRepository: SmsLogCustomRepository
) : SmsLogUseCase {

    @Transactional(readOnly = true)
    override suspend fun searchSmsLogs(param: SmsLogSearchParam, pageable: Pageable): Page<SmsLogResponse> {
        return smsLogRepository.findBySearchParam(param, pageable)
    }

    @Transactional(readOnly = true)
    override suspend fun searchAllSmsLogs(param: SmsLogSearchParam): List<SmsLogResponse> {
        return smsLogRepository.findAllBySearchParam(param)
    }
}
