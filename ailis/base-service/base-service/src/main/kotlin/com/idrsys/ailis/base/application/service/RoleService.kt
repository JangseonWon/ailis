package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.role.RoleRegisterCommand
import com.idrsys.ailis.base.application.dto.response.RoleResponse
import com.idrsys.ailis.base.application.required.repository.RoleCustomRepository
import com.idrsys.ailis.base.application.usecase.RoleUseCase
import com.idrsys.ailis.base.shared.mapper.RoleMapper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = false)
class RoleService(
    private val roleRepository: RoleCustomRepository,
    private val roleMapper: RoleMapper,
): RoleUseCase {
    @Transactional(readOnly = true)
    override fun getRoles(): Flow<RoleResponse> {
        return roleRepository.findAll().map(roleMapper::toResponse)
    }

    override suspend fun registerRole(command: RoleRegisterCommand, creator: String): RoleResponse {
        val now = LocalDateTime.now()
        val newRole = roleMapper.toDomain(command, creator, now)
        val regiRole = roleRepository.save(newRole)

        return roleMapper.toResponse(regiRole)
    }
}