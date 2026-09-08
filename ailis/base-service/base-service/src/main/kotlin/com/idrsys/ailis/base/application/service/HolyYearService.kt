package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearImportCommand
import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearRegisterCommand
import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearSearchParam
import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearUpdateCommand
import com.idrsys.ailis.base.application.dto.response.HolyYearImportResponse
import com.idrsys.ailis.base.application.dto.response.HolyYearResponse
import com.idrsys.ailis.base.application.required.external.SpcdeApiPort
import com.idrsys.ailis.base.application.required.repository.HolyYearCustomRepository
import com.idrsys.ailis.base.application.usecase.HolyYearUseCase
import com.idrsys.ailis.base.shared.exception.NotFoundException
import com.idrsys.ailis.base.shared.mapper.HolyYearMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Service
@Transactional(readOnly = false)
class HolyYearService(
    private val holyYearRepository: HolyYearCustomRepository,
    private val holyYearMapper: HolyYearMapper,
    private val spcdeApiPort: SpcdeApiPort
) : HolyYearUseCase {

    @Transactional(readOnly = true)
    override fun findAll(param: HolyYearSearchParam): Flow<HolyYearResponse> {
        return holyYearRepository.findAll(param)
            .map { holyYearMapper.toResponse(it) }
    }

    @Transactional(readOnly = true)
    override suspend fun getPage(param: HolyYearSearchParam, pageable: Pageable): Page<HolyYearResponse> {
        val total = holyYearRepository.count(param)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)

        val content = holyYearRepository.findAllPage(param, pageable)
            .map { holyYearMapper.toResponse(it) }
            .toList()

        return PageImpl(content, pageable, total)
    }

    override suspend fun register(command: HolyYearRegisterCommand, userId: String): HolyYearResponse {
        val holyYear = holyYearRepository.register(command, userId)
        return holyYearMapper.toResponse(holyYear)
    }

    override suspend fun update(holyId: Long, command: HolyYearUpdateCommand, userId: String): HolyYearResponse {
        val holyYear = holyYearRepository.update(holyId, command, userId)
            ?: throw NotFoundException("HolyYear($holyId)")
        return holyYearMapper.toResponse(holyYear)
    }

    override suspend fun delete(holyId: Long) {
        holyYearRepository.delete(holyId)
    }

    override suspend fun importHolidays(command: HolyYearImportCommand, userId: String): HolyYearImportResponse {
        val fetched = spcdeApiPort.fetchHolidays(command.applyYear)
            .filter { it.isHoliday == "Y" }
            .map { it.dateName to LocalDate.parse(it.locdate.toString(), DateTimeFormatter.ofPattern("yyyyMMdd")) }
            .toList()

        val existingByKey = holyYearRepository.findAll(HolyYearSearchParam(applyYear = command.applyYear))
            .toList()
            .associateBy { it.holyNm to it.holyDt }

        val toInsert = mutableListOf<HolyYearRegisterCommand>()
        var updatedCount = 0
        fetched.forEach { (holyNm, holyDt) ->
            val matched = existingByKey[holyNm to holyDt]
            if (matched != null) {
                holyYearRepository.update(
                    matched.holyId,
                    HolyYearUpdateCommand(holyNm, holyDt, command.applyYear, true),
                    userId
                )
                updatedCount++
            } else {
                toInsert.add(HolyYearRegisterCommand(holyNm, holyDt, command.applyYear, true))
            }
        }
        val insertedCount = if (toInsert.isEmpty()) 0 else holyYearRepository.batchInsert(toInsert, userId)

        return HolyYearImportResponse(command.applyYear, fetched.size, insertedCount, updatedCount)
    }
}
