package com.idrsys.ailis.base.adapter.web

import com.idrsys.ailis.base.application.dto.response.ResourceAuthorityResponse
import com.idrsys.ailis.base.application.usecase.ResourceUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import kotlinx.coroutines.flow.Flow
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/inner/resources")
@Tag(name = "ResourceInnerController", description = "리소스 내부 Controller")
class ResourceInnerController(
    private val resourceUseCase: ResourceUseCase
) {

    @GetMapping("/entry/all")
    @Operation(summary = "getResourceAuthorities", description = "리소스 권한 조회")
    fun getResourceAuthorities(
        @RequestParam resourceType: String
    ): Flow<ResourceAuthorityResponse> {
        return resourceUseCase.getResourceAuthorities(resourceType)
    }
}
