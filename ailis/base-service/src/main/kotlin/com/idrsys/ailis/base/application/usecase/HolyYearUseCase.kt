package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearImportCommand
import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearRegisterCommand
import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearSearchParam
import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearUpdateCommand
import com.idrsys.ailis.base.application.dto.response.HolyYearImportResponse
import com.idrsys.ailis.base.application.dto.response.HolyYearResponse
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface HolyYearUseCase {
    fun findAll(param: HolyYearSearchParam): Flow<HolyYearResponse>
    suspend fun getPage(param: HolyYearSearchParam, pageable: Pageable): Page<HolyYearResponse>
    suspend fun register(command: HolyYearRegisterCommand, userId: String): HolyYearResponse
    suspend fun update(holyId: Long, command: HolyYearUpdateCommand, userId: String): HolyYearResponse
    suspend fun delete(holyId: Long)
    suspend fun importHolidays(command: HolyYearImportCommand, userId: String): HolyYearImportResponse
}
