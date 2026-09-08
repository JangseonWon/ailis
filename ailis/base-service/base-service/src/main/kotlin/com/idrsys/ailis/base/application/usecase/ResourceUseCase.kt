package com.idrsys.ailis.base.application.usecase

import com.idrsys.ailis.base.application.dto.request.ResourceCreateCommand
import com.idrsys.ailis.base.application.dto.request.ResourceUpdateCommand
import com.idrsys.ailis.base.application.dto.request.resource.ResourceSearchParam
import com.idrsys.ailis.base.application.dto.response.ResourceAuthorityResponse
import com.idrsys.ailis.base.application.dto.response.ResourceResponse
import com.idrsys.ailis.base.domain.model.Resource
import com.idrsys.ailis.base.shared.vo.AuthenticationAdmin
import kotlinx.coroutines.flow.Flow
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable

interface ResourceUseCase {
    suspend fun getResourcePage(param: ResourceSearchParam, pageable: Pageable): Page<ResourceResponse>
    suspend fun getResource(id: Long): ResourceResponse
    fun getResourceAuthorities(resourceType: String): Flow<ResourceAuthorityResponse>
    suspend fun createResource(command: ResourceCreateCommand, authUser: AuthenticationAdmin): Resource
    suspend fun updateResource(id: Long, command: ResourceUpdateCommand, authUser: AuthenticationAdmin): ResourceResponse
    suspend fun deleteResource(id: Long, authUser: AuthenticationAdmin)
    fun searchResources(param: ResourceSearchParam): Flow<Resource>
}
