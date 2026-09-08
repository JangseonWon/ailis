package com.idrsys.ailis.base.application.required.repository

import com.idrsys.ailis.base.domain.model.RoleAuthMapping
import kotlinx.coroutines.flow.Flow

interface RoleAuthMappingCustomRepository {

    suspend fun save(roleAuthMapping: RoleAuthMapping): RoleAuthMapping

    suspend fun findById(roleAuthMpgId: Long): RoleAuthMapping?

    suspend fun findByRoleCdIn(roleCds: List<String>): List<RoleAuthMapping>

    fun findAll(): Flow<RoleAuthMapping>
}
