package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.smsEmailTmplMgmt.SmsEmailTmplMgmtCommand
import com.idrsys.ailis.base.application.dto.request.smsEmailTmplMgmt.SmsEmailTmplMgmtUpdateCommand
import com.idrsys.ailis.base.domain.model.SmsEmailTmplMgmt
import com.idrsys.ailis.base.application.dto.request.smsEmailTmplMgmt.SmsEmailTmplMgmtSearchParam
import com.idrsys.ailis.base.application.dto.response.SmsEmailTmplMgmtResponse
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface SmsEmailTmplMgmtUseCase {
    suspend fun findAll(param: SmsEmailTmplMgmtSearchParam, pageable: Pageable): Page<SmsEmailTmplMgmtResponse>
    suspend fun findById(tmplId: Long): SmsEmailTmplMgmtResponse
    suspend fun registerSmsEmailTmplMgmt(command: SmsEmailTmplMgmtCommand, creator: String): SmsEmailTmplMgmt
    suspend fun updateSmsEmailTmplMgmt(tmplId: Long, command: SmsEmailTmplMgmtUpdateCommand, updater: String): SmsEmailTmplMgmt
    suspend fun deleteSmsEmailTmplMgmt(tmplId: Long, updater: String)
}
