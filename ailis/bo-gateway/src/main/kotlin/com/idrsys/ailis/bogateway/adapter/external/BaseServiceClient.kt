package com.idrsys.ailis.bogateway.adapter.external

import com.idrsys.ailis.bogateway.application.dto.response.AdminInfoDto
import com.idrsys.ailis.bogateway.application.required.dto.AdminGetter
import com.idrsys.ailis.bogateway.domain.enums.LoginErrCode
import com.idrsys.ailis.bogateway.infrastructure.dto.AdminLoginLog
import com.idrsys.ailis.bogateway.infrastructure.dto.ResourceAuthority
import com.idrsys.ailis.bogateway.infrastructure.config.AppConfig
import com.idrsys.ailis.bogateway.infrastructure.dto.UserDetailsResponse
import com.idrsys.web.exception.UserDefinedException
import io.github.oshai.kotlinlogging.KotlinLogging
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody
import org.springframework.web.reactive.function.client.awaitBodyOrNull
import reactor.core.publisher.Mono

@Component
class BaseServiceClient(
    webClientBuilder: WebClient.Builder, serviceEndpointList: AppConfig.ServiceEndpointList
) : AdminGetter {
    private val log = KotlinLogging.logger {}

    private val client = webClientBuilder.baseUrl("${serviceEndpointList.services.find { it.name == "base-service"}?.endPoint ?: ""}").build()

    suspend fun getResourceAuthorities(resourceType: String): List<ResourceAuthority> {
        log.debug { "base-service 권한 정보 조회 - resourceType: $resourceType" }

        return client.get()
            .uri {
                it.path("/api/inner/resources/entry/all")
                    .queryParam("resourceType", resourceType)
                    .build()
            }
            .retrieve()
            .awaitBody<List<ResourceAuthority>>()
    }

    suspend fun findByUsername(username: String): UserDetailsResponse =
        client.get()
            .uri {
                it.path("/api/inner/admin/authinfo")
                    .queryParam("username", username)
                    .build()
            }
            .retrieve()
            .onStatus({ it.isSameCodeAs(HttpStatus.NOT_FOUND) }) { Mono.error(UserDefinedException(LoginErrCode.UNKNOWN_ERR.code, LoginErrCode.UNKNOWN_ERR.msg)) }
            .awaitBody<UserDetailsResponse>()

    override suspend fun getAdminInfo(adminId: String): AdminInfoDto =
        client.get()
            .uri {
                it.path("/api/inner/admin/info")
                    .queryParam("adminId", adminId)
                    .build()
            }
            .retrieve()
            .onStatus({ it.isSameCodeAs(HttpStatus.NOT_FOUND) }) { Mono.error(UserDefinedException(LoginErrCode.UNKNOWN_ERR.code, LoginErrCode.UNKNOWN_ERR.msg)) }
            .awaitBody<AdminInfoDto>()
}
