package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearSearchParam
import com.idrsys.ailis.base.application.dto.response.HolyYearResponse
import com.idrsys.ailis.base.application.required.repository.HolyYearCustomRepository
import com.idrsys.ailis.base.application.usecase.HolyYearUseCase
import com.idrsys.ailis.base.shared.mapper.HolyYearMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.springframework.stereotype.Service

@Service
class HolyYearService(
    private val holyYearRepository: HolyYearCustomRepository,
    private val holyYearMapper: HolyYearMapper
) : HolyYearUseCase {
    override fun findAll(param: HolyYearSearchParam): Flow<HolyYearResponse> {
        return holyYearRepository.findAll(param)
            .map { holyYearMapper.toResponse(it) }
    }
}
