package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.system.SysCodeRegisterCommand
import com.idrsys.ailis.base.application.dto.request.system.SysCodeSearchParam
import com.idrsys.ailis.base.application.dto.request.system.SysCodeUpdateCommand
import com.idrsys.ailis.base.application.dto.response.SysCodeResponse
import com.idrsys.ailis.base.application.required.repository.SysCodeCustomRepository
import com.idrsys.ailis.base.application.usecase.SysCodeUseCase
import com.idrsys.ailis.base.shared.exception.AlreadyExistsException
import com.idrsys.ailis.base.shared.exception.NotFoundException
import com.idrsys.ailis.base.shared.mapper.SystemCodeMapper
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import java.time.LocalDateTime

@Service
class SysCodeService(
    private val sysCodeRepository: SysCodeCustomRepository,
    private val sysCodeMapper: SystemCodeMapper
) : SysCodeUseCase {
    override suspend fun searchSysCodes(searchParam: SysCodeSearchParam, pageable: Pageable): Page<SysCodeResponse> {
        val sysCodePage = sysCodeRepository.findBySearchParam(searchParam, pageable)
        return sysCodePage.map { sysCode -> sysCodeMapper.toResponse(sysCode) }
    }

    override suspend fun registerSysCode(command: SysCodeRegisterCommand, creator: String): SysCodeResponse {
        if (sysCodeRepository.existsById(command.cd)) {
            throw AlreadyExistsException("이미 존재하는 ID입니다: ${command.cd}")
        }
        val now = LocalDateTime.now()
        val newSysCode = sysCodeMapper.toDomain(command, creator, now).apply { setAsNew() }
        val sysCode = sysCodeRepository.save(newSysCode)
        return sysCodeMapper.toResponse(sysCode)
    }

    override suspend fun updateSysCode(cd: String, command: SysCodeUpdateCommand, updater: String): SysCodeResponse {
        val sysCode = sysCodeRepository.findById(cd) ?: throw NotFoundException(cd)
        sysCode.update(command, updater)
        val updateSysCode = sysCodeRepository.save(sysCode)
        return sysCodeMapper.toResponse(updateSysCode)
    }

    override suspend fun searchChildrenSysCodes(cateCds: List<String>): Map<String, List<SysCodeResponse>> {
        val sysCodes = sysCodeRepository.findByCateCds(cateCds)

        return sysCodes
            .groupBy { it.cateCd ?: "" }
            .mapValues { (_, codes) ->
                codes.map { sysCodeMapper.toResponse(it) }
            }
    }
}