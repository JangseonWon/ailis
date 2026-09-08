package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.smsEmailTmplMgmt.SmsEmailTmplMgmtSearchParam
import com.idrsys.ailis.base.application.dto.response.SmsEmailTmplMgmtResponse
import com.idrsys.ailis.base.application.required.repository.SmsEmailTmplMgmtRepository
import com.idrsys.ailis.base.application.usecase.SmsEmailTmplMgmtUseCase
import com.idrsys.ailis.base.shared.exception.NotFoundException
import com.idrsys.ailis.base.application.dto.request.smsEmailTmplMgmt.SmsEmailTmplMgmtCommand
import com.idrsys.ailis.base.application.dto.request.smsEmailTmplMgmt.SmsEmailTmplMgmtUpdateCommand
import com.idrsys.ailis.base.domain.model.SmsEmailTmplMgmt
import com.idrsys.ailis.base.shared.mapper.SmsEmailTmplMgmtMapper
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = false)
class SmsEmailTmplMgmtService(
    private val smsEmailTmplMgmtRepository: SmsEmailTmplMgmtRepository,
    private val smsEmailTmplMgmtMapper: SmsEmailTmplMgmtMapper
) : SmsEmailTmplMgmtUseCase {

    @Transactional(readOnly = true)
    override suspend fun findAll(param: SmsEmailTmplMgmtSearchParam, pageable: Pageable): Page<SmsEmailTmplMgmtResponse> {
        val content = smsEmailTmplMgmtRepository.findAll(param, pageable)
            .map(smsEmailTmplMgmtMapper::toResponse)
            .toList()
        val total = smsEmailTmplMgmtRepository.count(param)
        return PageImpl(content, pageable, total)
    }

    @Transactional(readOnly = true)
    override suspend fun findById(tmplId: Long): SmsEmailTmplMgmtResponse {
        val smsEmailTmplMgmt = smsEmailTmplMgmtRepository.findById(tmplId)
            ?: throw NotFoundException("SMS/이메일 템플릿을 찾을 수 없습니다: $tmplId")

        return smsEmailTmplMgmtMapper.toResponse(smsEmailTmplMgmt)
    }

    override suspend fun registerSmsEmailTmplMgmt(command: SmsEmailTmplMgmtCommand, creator: String): SmsEmailTmplMgmt {
        val newTemplate = smsEmailTmplMgmtMapper.toDomain(command, creator, LocalDateTime.now()).apply { setAsNew() }
        return smsEmailTmplMgmtRepository.save(newTemplate)
    }

    override suspend fun updateSmsEmailTmplMgmt(tmplId: Long, command: SmsEmailTmplMgmtUpdateCommand, updater: String): SmsEmailTmplMgmt {
        val smsEmailTmplMgmt = smsEmailTmplMgmtRepository.findById(tmplId)
            ?: throw NotFoundException("SMS/이메일 템플릿을 찾을 수 없습니다: $tmplId")

        smsEmailTmplMgmt.update(command, updater)

        return smsEmailTmplMgmtRepository.save(smsEmailTmplMgmt)
    }

    override suspend fun deleteSmsEmailTmplMgmt(tmplId: Long, updater: String) {
        smsEmailTmplMgmtRepository.findById(tmplId)
            ?: throw NotFoundException("SMS/이메일 템플릿을 찾을 수 없습니다: $tmplId")

        smsEmailTmplMgmtRepository.deleteById(tmplId)
    }
}
