package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.bzval.BzValCreateCommand
import com.idrsys.ailis.base.application.dto.request.bzval.BzValSearchParam
import com.idrsys.ailis.base.application.dto.request.bzval.BzValUpdateCommand
import com.idrsys.ailis.base.application.dto.response.BzValResponse
import com.idrsys.ailis.base.application.usecase.BzValUseCase
import com.idrsys.ailis.base.domain.model.BzVal
import com.idrsys.ailis.base.application.required.repository.BzValRepository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.toList
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = true)
class BzValService(
    private val bzValRepository: BzValRepository
) : BzValUseCase {

    override suspend fun getBzValList(searchParam: BzValSearchParam, pageable: Pageable): Page<BzValResponse> {
        val totalElements = bzValRepository.count(searchParam)
        val content = bzValRepository.findAll(searchParam, pageable).toList()

        return PageImpl(content, pageable, totalElements)
    }

    override suspend fun getBzValById(bzValId: String): BzVal? {
        return bzValRepository.findById(bzValId)
    }

    @Transactional(readOnly = false)
    override suspend fun createBzVal(command: BzValCreateCommand, creator: String): BzVal {
        val now = LocalDateTime.now()

        val newBzVal = BzVal(
            cateCd = command.cateCd,
            itemVal01 = command.itemVal01,
            itemVal02 = command.itemVal02,
            itemVal03 = command.itemVal03,
            itemVal04 = command.itemVal04,
            itemVal05 = command.itemVal05,
            itemVal06 = command.itemVal06,
            itemVal07 = command.itemVal07,
            itemVal08 = command.itemVal08,
            itemVal09 = command.itemVal09,
            itemVal10 = command.itemVal10,
            useYn = true,
            creator = creator,
            createDtime = now,
            updater = creator,
            updateDtime = now
        )

        return bzValRepository.save(newBzVal)
    }

    @Transactional(readOnly = false)
    override suspend fun updateBzVal(bzValId: String, command: BzValUpdateCommand, updater: String): BzVal {
        val existingBzVal = bzValRepository.findById(bzValId)
            ?: throw IllegalArgumentException("존재하지 않는 업무기준데이터 ID입니다: $bzValId")

        existingBzVal.update(
            cateCd = command.cateCd,
            itemVal01 = command.itemVal01,
            itemVal02 = command.itemVal02,
            itemVal03 = command.itemVal03,
            itemVal04 = command.itemVal04,
            itemVal05 = command.itemVal05,
            itemVal06 = command.itemVal06,
            itemVal07 = command.itemVal07,
            itemVal08 = command.itemVal08,
            itemVal09 = command.itemVal09,
            itemVal10 = command.itemVal10,
            updater = updater
        )

        return bzValRepository.save(existingBzVal)
    }

    @Transactional(readOnly = false)
    override suspend fun deleteBzVal(bzValId: String, updater: String): Boolean {
        return bzValRepository.deleteById(bzValId, updater)
    }

    override suspend fun countBzVal(searchParam: BzValSearchParam): Long {
        return bzValRepository.count(searchParam)
    }

    override fun getBzValByCateCd(cateCd: String): Flow<BzVal> {
        return bzValRepository.findByCateCd(cateCd)
    }
}
