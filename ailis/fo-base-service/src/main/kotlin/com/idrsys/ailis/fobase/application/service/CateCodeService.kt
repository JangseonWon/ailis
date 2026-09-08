package com.idrsys.ailis.fobase.application.service

import com.idrsys.ailis.fobase.application.dto.request.category.CateCodeRegisterCommand
import com.idrsys.ailis.fobase.application.dto.request.category.CateCodeSearchParam
import com.idrsys.ailis.fobase.application.dto.request.category.CateCodeUpdateCommand
import com.idrsys.ailis.fobase.application.dto.response.CateCodeResponse
import com.idrsys.ailis.fobase.application.dto.response.SysCodeResponse
import com.idrsys.ailis.fobase.application.required.repository.CateCodeCustomRepository
import com.idrsys.ailis.fobase.application.required.repository.SysCodeCustomRepository
import com.idrsys.ailis.fobase.application.usecase.CateCodeUseCase
import com.idrsys.ailis.fobase.shared.exception.AlreadyExistsException
import com.idrsys.ailis.fobase.shared.exception.NotFoundException
import com.idrsys.ailis.fobase.shared.mapper.CateCodeMapper
import com.idrsys.ailis.fobase.shared.mapper.SystemCodeMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional
class CateCodeService(
    private val cateCodeRepository: CateCodeCustomRepository,
    private val sysCodeRepository: SysCodeCustomRepository,
    private val cateCodeMapper: CateCodeMapper,
    private val sysCodeMapper: SystemCodeMapper
) : CateCodeUseCase {
    @Transactional(readOnly = true)
    override suspend fun searchCateCodes(searchParam: CateCodeSearchParam, pageable: Pageable): Page<CateCodeResponse> {
        val cateCodePage = cateCodeRepository.findBySearchParam(searchParam, pageable)
        return cateCodePage.map { cate -> cateCodeMapper.toResponse(cate) }
    }

    override suspend fun registerCateCode(command: CateCodeRegisterCommand, creator: String): CateCodeResponse {
        if (cateCodeRepository.existsById(command.cateCd)) {
            throw AlreadyExistsException("이미 존재하는 ID입니다: ${command.cateCd}")
        }
        val now = LocalDateTime.now()
        val newCateCode = cateCodeMapper.toDomain(command, creator, now).apply { setAsNew() }
        val cateCode = cateCodeRepository.save(newCateCode)
        return cateCodeMapper.toResponse(cateCode)
    }

    override suspend fun updateCateCode(cateCd: String, command: CateCodeUpdateCommand, updater: String): CateCodeResponse {
        val cateCode = cateCodeRepository.findById(cateCd) ?: throw NotFoundException(cateCd)
        cateCode.update(command, updater)
        val updateCateCode = cateCodeRepository.save(cateCode)
        return cateCodeMapper.toResponse(updateCateCode)
    }

    @Transactional(readOnly = true)
    override suspend fun searchCateSubCodes(cateCd: String, pageable: Pageable): Page<SysCodeResponse> {
        val sysCodePage = sysCodeRepository.findByCateCode(cateCd, pageable)
        return sysCodePage.map { sysCode -> sysCodeMapper.toResponse(sysCode) }
    }

}