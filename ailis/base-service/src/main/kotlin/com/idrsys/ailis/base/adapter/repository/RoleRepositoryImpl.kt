package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.application.required.repository.RoleCustomRepository
import com.idrsys.ailis.base.domain.model.RoleAuthMapping
import kotlinx.coroutines.flow.Flow
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository

@Repository
interface RoleDataRepository : CoroutineCrudRepository<RoleAuthMapping, Long>

@Repository
class RoleRepositoryImpl(
    private val roleDataRepository: RoleDataRepository,
) : RoleCustomRepository {

    override suspend fun save(role: RoleAuthMapping): RoleAuthMapping {
        return roleDataRepository.save(role)
    }

    override fun findAll(): Flow<RoleAuthMapping> {
        return roleDataRepository.findAll()
    }
}

