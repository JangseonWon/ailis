package com.idrsys.ailis.base.adapter.repository

import com.idrsys.ailis.base.domain.model.RoleAuthMapping
import com.idrsys.ailis.base.application.required.repository.RoleAuthMappingCustomRepository
import kotlinx.coroutines.flow.Flow
import org.springframework.data.repository.Repository

@org.springframework.stereotype.Repository
interface RoleAuthMappingDataRepository : Repository<RoleAuthMapping, Long>, RoleAuthMappingCustomRepository
