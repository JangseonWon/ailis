package com.idrsys.ailis.fotst.adapter.external

import com.idrsys.ailis.fotst.application.dto.response.inner.AttachedFileGroupResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.BaseAttachedFileResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.BaseDepartmentResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.BaseHolyYearResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.BaseUserAutoCompleteResponse
import com.idrsys.ailis.fotst.application.dto.response.inner.BaseUserResponse
import com.idrsys.ailis.fotst.application.required.external.BaseServicePort
import com.idrsys.ailis.fotst.infrastructure.config.AppConfig
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactor.awaitSingle
import kotlinx.coroutines.reactive.asFlow
import org.springframework.core.io.buffer.DataBufferUtils
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import org.springframework.web.reactive.function.client.awaitBody
import org.springframework.web.reactive.function.client.awaitBodilessEntity
import org.springframework.web.reactive.function.client.bodyToFlux

@Component
class BaseServiceClient(
    webClientBuilder: WebClient.Builder,
    appConfig: AppConfig
) : BaseServicePort {
    private val client: WebClient

    init {
        val serviceEndpoint = appConfig.services.find { it.name == "fo-base-service" }?.endPoint
            ?: throw IllegalStateException("fo-base-service endpoint not found in configuration")
        client = webClientBuilder.baseUrl(serviceEndpoint).build()
    }

    override suspend fun getUser(userId: String?): BaseUserResponse? {
        return try {
            client.get()
                .uri("/api/inner/users/{userId}", userId)
                .retrieve()
                .awaitBody<BaseUserResponse>()
        } catch (ex: WebClientResponseException.NotFound) {
            null
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun getUserAutoCompleteList(creatorNm: String?): List<BaseUserAutoCompleteResponse>? {
        if (creatorNm.isNullOrBlank()) return emptyList()
        return try {
            client.get()
                .uri { uriBuilder ->
                    uriBuilder.path("/api/inner/users/autoComplete")
                        .queryParam("userIdNm", creatorNm)
                        .build()
                }
                .retrieve()
                .awaitBody<List<BaseUserAutoCompleteResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun getDepartmentsByIds(deptCds: List<String>): List<BaseDepartmentResponse>? {
        if (deptCds.isEmpty()) return emptyList()
        return try {
            client.get()
                .uri { uriBuilder ->
                    uriBuilder.path("/api/inner/departments/byDeptCds")
                        .queryParam("deptCds", deptCds.joinToString(","))
                        .build()
                }
                .retrieve()
                .awaitBody<List<BaseDepartmentResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun getAttachedFilesByGroupList(groupList: List<String>): List<AttachedFileGroupResponse>? {
        if (groupList.isEmpty()) return emptyList()
        return try {
            client.get()
                .uri { uriBuilder ->
                    uriBuilder.path("/api/inner/attachments/group-list")
                        .queryParam("groupList", groupList.joinToString(","))
                        .build()
                }
                .retrieve()
                .awaitBody<List<AttachedFileGroupResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun findDepartmentById(departmentId: String?): BaseDepartmentResponse? {
        return try {
            client.get()
                .uri("/api/inner/departments/{departmentId}", departmentId)
                .retrieve()
                .awaitBody<BaseDepartmentResponse>()
        } catch (ex: WebClientResponseException.NotFound) {
            null
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun getAttachedFilesByGroupId(groupId: String): List<BaseAttachedFileResponse>? {
        return try {
            client.get()
                .uri("/api/inner/attachments/by-groupid/{groupId}", groupId)
                .retrieve()
                .awaitBody<List<BaseAttachedFileResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun downloadFile(attachedFileId: String): ByteArray {
        return client.get()
            .uri("/api/inner/attachments/download/{id}", attachedFileId)
            .retrieve()
            .bodyToFlux<org.springframework.core.io.buffer.DataBuffer>()
            .let { DataBufferUtils.join(it) }
            .awaitSingle()
            .let { buffer ->
                val bytes = ByteArray(buffer.readableByteCount())
                buffer.read(bytes)
                DataBufferUtils.release(buffer)
                bytes
            }
    }

    override suspend fun logicallyDeleteAttachedFileGroup(groupId: String) {
        try {
            client.delete()
                .uri("/api/inner/attachments/groups/{groupId}", groupId)
                .retrieve()
                .awaitBodilessEntity()
        } catch (ex: Exception) {
            throw ex
        }
    }

    override suspend fun getHolyYears(years: List<Int>): List<BaseHolyYearResponse> {
        return years.distinct().flatMap { year ->
            try {
                client.get()
                    .uri { uriBuilder ->
                        uriBuilder
                            .path("/api/holy-year")
                            .queryParam("applyYear", year.toString())
                            .queryParam("useYn", "true")
                            .build()
                    }
                    .retrieve()
                    .bodyToFlux<BaseHolyYearResponse>()
                    .asFlow()
                    .toList()
            } catch (ex: Exception) {
                emptyList()
            }
        }
    }
}
