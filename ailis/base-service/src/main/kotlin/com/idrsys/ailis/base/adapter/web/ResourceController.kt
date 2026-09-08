package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.adapter.kafka.ResourceEventPublisher
import com.idrsys.ailis.base.application.dto.request.ResourceCreateCommand
import com.idrsys.ailis.base.application.dto.request.ResourceUpdateCommand
import com.idrsys.ailis.base.application.dto.request.resource.ResourceSearchParam
import com.idrsys.ailis.base.application.dto.response.ResourceResponse
import com.idrsys.ailis.base.application.usecase.ResourceUseCase
import com.idrsys.ailis.base.domain.model.Resource
import com.idrsys.ailis.base.shared.vo.AuthenticationAdmin
import com.idrsys.web.annotation.JwtAuthorization
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springdoc.core.annotations.ParameterObject
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.data.web.PageableDefault
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/resources")
@Tag(name = "ResourceController", description = "리소스 Controller")
class ResourceController(
    private val resourceUseCase: ResourceUseCase,
    private val resourceEventPublisher: ResourceEventPublisher,
) {
    @GetMapping
    @Operation(summary = "getResource", description = "리소스 목록 조회")
    suspend fun getResourcePage(
        @ParameterObject param: ResourceSearchParam,
        @PageableDefault(page = 0, size = 20) pageable: Pageable
    ): Page<ResourceResponse> {
        return resourceUseCase.getResourcePage(param, pageable)
    }

    @GetMapping("/{resourceId}")
    @Operation(summary = "getResource", description = "리소스 목록 조회")
    suspend fun getResource(
        @PathVariable resourceId: Long,
    ): ResourceResponse {
        return resourceUseCase.getResource(resourceId)
    }

    @PostMapping
    @Operation(summary = "createResource", description = "리소스 생성")
    suspend fun createResource(@RequestBody command: ResourceCreateCommand, @JwtAuthorization auth: AuthenticationAdmin): Resource {
        // 발행은 유스케이스(@Transactional) 리턴 후 = 커밋 후여야 한다 — ResourceEventPublisher 참고
        return resourceUseCase.createResource(command, auth).also {
            resourceEventPublisher.publishChanged(it.resourceId, ResourceEventPublisher.ACTION_CREATED)
        }
    }

    @PutMapping("/{resourceId}")
    @Operation(summary = "updateResource", description = "리소스 수정")
    suspend fun updateResource(
        @PathVariable resourceId: Long,
        @RequestBody command: ResourceUpdateCommand,
        @JwtAuthorization auth: AuthenticationAdmin
    ): ResourceResponse {
        return resourceUseCase.updateResource(resourceId, command, auth).also {
            resourceEventPublisher.publishChanged(resourceId, ResourceEventPublisher.ACTION_UPDATED)
        }
    }

    @DeleteMapping("/{resourceId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "deleteResource", description = "리소스 삭제")
    suspend fun deleteResource(
        @PathVariable resourceId: Long,
        @JwtAuthorization auth: AuthenticationAdmin
    ) {
        resourceUseCase.deleteResource(resourceId, auth)
        resourceEventPublisher.publishChanged(resourceId, ResourceEventPublisher.ACTION_DELETED)
    }

    @GetMapping("/search")
    @Operation(summary = "searchResourcesAsList", description = "리소스 목록 팝업 리스트 조회")
    fun searchResourcesAsList(
        @ParameterObject param: ResourceSearchParam
    ): Flow<Resource> {
        return resourceUseCase.searchResources(param)
    }
}
