package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.bzstnd.BzStndCodeRegisterCommand
import com.idrsys.ailis.base.application.dto.request.bzstnd.BzStndCodeSearchParam
import com.idrsys.ailis.base.application.dto.request.bzstnd.BzStndCodeUpdateCommand
import com.idrsys.ailis.base.application.dto.response.BzStndCodeResponse
import com.idrsys.ailis.base.application.required.repository.BzStndCodeRepository
import com.idrsys.ailis.base.application.usecase.BzStndCodeUseCase
import com.idrsys.ailis.base.domain.model.BzStndCode
import com.idrsys.ailis.base.shared.exception.AlreadyExistsException
import com.idrsys.ailis.base.shared.exception.NotFoundException
import com.idrsys.ailis.base.shared.mapper.BzStndCodeMapper
import kotlinx.coroutines.flow.Flow
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = true)
class BzStndCodeService(
    private val bzStndCodeRepository: BzStndCodeRepository,
    private val bzStndCodeMapper: BzStndCodeMapper
) : BzStndCodeUseCase {
    override suspend fun getBzStndCodeList(searchParam: BzStndCodeSearchParam): Flow<BzStndCode> {
        return bzStndCodeRepository.findAll(searchParam)
    }

    @Transactional(readOnly = false)
    override suspend fun registerBzStndCode(command: BzStndCodeRegisterCommand, creator: String): BzStndCodeResponse {
        if (bzStndCodeRepository.existsById(command.cateCd)) {
            throw AlreadyExistsException("이미 존재하는 ID입니다: ${command.cateCd}")
        }

        val now = LocalDateTime.now()
        val newBzStndCode = bzStndCodeMapper.toDomain(command, creator, now).apply { setAsNew() }
        val bzStndCode = bzStndCodeRepository.save(newBzStndCode)
        return bzStndCodeMapper.toResponse(bzStndCode)
    }

    @Transactional(readOnly = false)
    override suspend fun updateBzStndCode(cateCd: String, command: BzStndCodeUpdateCommand, updater: String): BzStndCodeResponse {
        val bzStndCode = bzStndCodeRepository.findById(cateCd) ?: throw NotFoundException(cateCd)

        bzStndCode.update(command, updater)

        val updateBzStndCode = bzStndCodeRepository.save(bzStndCode)

        return bzStndCodeMapper.toResponse(updateBzStndCode)
    }
}