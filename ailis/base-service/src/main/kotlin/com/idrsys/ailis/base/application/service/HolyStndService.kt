package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.holyStnd.HolyStndSearchParam
import com.idrsys.ailis.base.application.dto.response.HolyStndResponse
import com.idrsys.ailis.base.application.required.repository.HolyStndCustomRepository
import com.idrsys.ailis.base.application.usecase.HolyStndUseCase
import com.idrsys.ailis.base.shared.mapper.HolyStndMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.springframework.stereotype.Service

@Service
class HolyStndService(
    private val holyStndRepository: HolyStndCustomRepository,
    private val holyStndMapper: HolyStndMapper
) : HolyStndUseCase {
    override fun findAll(param: HolyStndSearchParam): Flow<HolyStndResponse> {
        return holyStndRepository.findAll(param)
            .map { holyStndMapper.toResponse(it) }
    }
}