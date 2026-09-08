package com.idrsys.ailis.base.application.required.repository

import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearRegisterCommand
import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearSearchParam
import com.idrsys.ailis.base.application.dto.request.holyYear.HolyYearUpdateCommand
import com.idrsys.ailis.base.domain.model.HolyYear
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Pageable

interface HolyYearCustomRepository {
    fun findAll(param: HolyYearSearchParam): Flow<HolyYear>
    fun findAllPage(param: HolyYearSearchParam, pageable: Pageable): Flow<HolyYear>
    suspend fun count(param: HolyYearSearchParam): Long
    suspend fun findById(holyId: Long): HolyYear?
    suspend fun register(command: HolyYearRegisterCommand, userId: String): HolyYear
    suspend fun update(holyId: Long, command: HolyYearUpdateCommand, userId: String): HolyYear?
    suspend fun delete(holyId: Long): Boolean
    suspend fun batchInsert(commands: List<HolyYearRegisterCommand>, userId: String): Int
}
