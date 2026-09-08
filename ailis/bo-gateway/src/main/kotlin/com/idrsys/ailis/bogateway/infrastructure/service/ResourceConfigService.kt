package com.idrsys.ailis.bogateway.infrastructure.service

import com.idrsys.ailis.bogateway.adapter.external.BaseServiceClient
import com.idrsys.ailis.bogateway.infrastructure.dto.ResourceAuthority
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.stereotype.Service

@Service
class ResourceConfigService(
    private val baseServiceClient: BaseServiceClient
) {
    private val log = KotlinLogging.logger {}

    suspend fun getResourceAuthorityList(resourceType: String): List<ResourceAuthority> {
        return try {
            log.debug { "권한 정보 조회 시작 - resourceType: $resourceType" }
            val resourceList = baseServiceClient.getResourceAuthorities(resourceType)
            log.debug { "권한 정보 조회 완료 - 개수: ${resourceList.size}" }
            resourceList
        } catch (e: Exception) {
            log.error(e) { "권한 정보 조회 실패 - resourceType: $resourceType" }
            throw RuntimeException("권한정보 조회 실패", e)
        }
    }
}
