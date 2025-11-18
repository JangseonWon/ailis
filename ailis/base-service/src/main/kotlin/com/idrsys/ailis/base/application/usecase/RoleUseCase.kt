package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.role.RoleRegisterCommand
import com.idrsys.ailis.base.application.dto.response.RoleResponse
import kotlinx.coroutines.flow.Flow

interface RoleUseCase {
    fun getRoles(): Flow<RoleResponse>
    suspend fun registerRole(command: RoleRegisterCommand, creator: String): RoleResponse
}
