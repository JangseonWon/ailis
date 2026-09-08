package com.idrsys.ailis.base.application.required.repository

import com.idrsys.ailis.base.application.dto.request.smsEmailTmplMgmt.SmsEmailTmplMgmtSearchParam
import com.idrsys.ailis.base.domain.model.SmsEmailTmplMgmt
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Pageable

interface SmsEmailTmplMgmtRepository {
    fun findAll(param: SmsEmailTmplMgmtSearchParam, pageable: Pageable): Flow<SmsEmailTmplMgmt>
    suspend fun count(param: SmsEmailTmplMgmtSearchParam): Long
    suspend fun save(smsEmailTmplMgmt: SmsEmailTmplMgmt): SmsEmailTmplMgmt
    suspend fun findById(tmplId: Long): SmsEmailTmplMgmt?
    suspend fun deleteById(tmplId: Long)
}
