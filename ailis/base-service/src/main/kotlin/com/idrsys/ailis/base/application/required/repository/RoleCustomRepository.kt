package com.idrsys.ailis.base.application.required.repository

import com.idrsys.ailis.base.domain.model.RoleAuthMapping
import kotlinx.coroutines.flow.Flow

interface RoleCustomRepository {

    suspend fun save(role: RoleAuthMapping): RoleAuthMapping

    fun findAll(): Flow<RoleAuthMapping>
}

