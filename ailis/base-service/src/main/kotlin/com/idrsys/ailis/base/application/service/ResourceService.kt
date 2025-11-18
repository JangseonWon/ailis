package com.idrsys.ailis.base.application.service

import com.idrsys.ailis.base.application.dto.request.ResourceCreateCommand
import com.idrsys.ailis.base.application.dto.request.ResourceUpdateCommand
import com.idrsys.ailis.base.application.dto.request.resource.ResourceSearchParam
import com.idrsys.ailis.base.application.dto.response.ResourceAuthorityResponse
import com.idrsys.ailis.base.application.dto.response.ResourceResponse
import com.idrsys.ailis.base.application.required.repository.ResourceCustomRepository
import com.idrsys.ailis.base.application.usecase.ResourceUseCase
import com.idrsys.ailis.base.domain.enums.ResourceMethodEnum
import com.idrsys.ailis.base.domain.model.Resource
import com.idrsys.ailis.base.shared.exception.NotFoundException
import com.idrsys.ailis.base.shared.mapper.ResourceMapper
import com.idrsys.ailis.base.shared.vo.AuthenticationAdmin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.toList
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDateTime

@Service
@Transactional(readOnly = true)
class ResourceService(
    private val resourceRepository: ResourceCustomRepository,
    private val resourceMapper: ResourceMapper,
) : ResourceUseCase {
    override suspend fun getResourcePage(param: ResourceSearchParam,  pageable: Pageable): Page<ResourceResponse> {
        val total = resourceRepository.countResources(param)
        if (total == 0L) return PageImpl(emptyList(), pageable, 0)
        val resources = resourceRepository.findResources(param, pageable)
        val re = resources.map { resourceMapper.toResponse(it) }.toList()

        return PageImpl(re, pageable, total)
    }

    override suspend fun getResource(id: Long): ResourceResponse {
        val resource = resourceRepository.findById(id) ?: throw NotFoundException("리소스를 찾을 수 없습니다: $id")
        return resourceMapper.toResponse(resource)
    }

    override fun getResourceAuthorities(resourceType: String): Flow<ResourceAuthorityResponse> {
        return resourceRepository.findResourceAuthoritiesWithConditions(resourceType)
            .map { resource ->
                ResourceAuthorityResponse(
                    resourceUrl = resource.path,
                    method = resource.method?.let { ResourceMethodEnum.valueOf(it.uppercase()) },
                    depth = resource.depth,
                    authorities = resource.authCd.split(",").map { it.trim() }.toSet()
                )
                }
            }

    @Transactional(readOnly = false)
    override suspend fun createResource(command: ResourceCreateCommand, authUser: AuthenticationAdmin): Resource {
        val resource = resourceMapper.toDomain(command, authUser.adminId, LocalDateTime.now())
        return resourceRepository.save(resource)
    }

    @Transactional(readOnly = false)
    override suspend fun updateResource(id: Long, command: ResourceUpdateCommand, authUser: AuthenticationAdmin): ResourceResponse {
        val resource = resourceRepository.findById(id) ?: throw NotFoundException("리소스를 찾을 수 없습니다: $id")
        val now = LocalDateTime.now()
        resource.update(command)
        resource.auditUpdate(authUser.adminId, now)
        val updateResource = resourceRepository.save(resource)
        return resourceMapper.toResponse(updateResource)

    }

    override fun searchResources(param: ResourceSearchParam): Flow<Resource> {
        return resourceRepository.searchResources(param)
    }


}
