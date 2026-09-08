package com.idrsys.ailis.req.adapter.external

import com.idrsys.ailis.req.infrastructure.config.AppConfig
import com.idrsys.ailis.req.application.dto.request.sms.SmsSendCommand
import com.idrsys.ailis.req.application.dto.response.inner.*
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.reactive.asFlow
import com.idrsys.ailis.req.application.required.external.BaseServicePort
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.core.io.buffer.DataBufferUtils
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody
import org.springframework.web.reactive.function.client.WebClientResponseException
import org.springframework.web.reactive.function.client.awaitBodilessEntity
import org.springframework.web.reactive.function.client.bodyToFlux

@Component
class BaseServiceClient(
    webClientBuilder: WebClient.Builder,
    appConfig: AppConfig
) : BaseServicePort {
    private val log = KotlinLogging.logger {}
    private val client: WebClient

    init {
        val serviceEndpoint = appConfig.services.find { it.name == "base-service" }?.endPoint
            ?: throw IllegalStateException("base-service endpoint not found in configuration")
        client = webClientBuilder.baseUrl(serviceEndpoint).build()
    }

    override suspend fun sendSms(command: SmsSendCommand) {
        client.post()
            .uri("/api/inner/sms/send")
            .bodyValue(command)
            .retrieve()
            .awaitBodilessEntity()
    }

    override suspend fun getUser(userId: String?): BaseUserResponse? {
        return try {
            client.get()
                .uri("/api/inner/users/{userId}", userId)
                .retrieve()
                .awaitBody<BaseUserResponse>()
        } catch (ex: WebClientResponseException.NotFound) {
            null // 404 [ user Table과 join이 되지 않을 때 scs_cust_contract.cntr_pic_id 는 nullable이라 통과하게 생성함
        } catch (ex: Exception) {
            null
        }
    }
    override suspend fun getUsers(): List<BaseUserResponse>? {
        return try {
            client.get()
                .uri("/api/inner/users")
                .retrieve()
                .awaitBody<List<BaseUserResponse>>()
        }catch (ex: Exception) {
            null
        }
    }

    override suspend fun getUsersByIds(userIds: List<String>): List<BaseUserResponse>? {
        if (userIds.isEmpty()) return emptyList()
        return try {
            client.get()
                .uri { uriBuilder ->
                    uriBuilder
                        .path("/api/inner/users/byids")
                        .queryParam("ids", userIds.joinToString(","))
                        .build()
                }
                .retrieve()
                .awaitBody<List<BaseUserResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun getUserAutoCompleteList(
        creatorNm: String?
    ): List<BaseUserAutoCompleteResponse>? {
        if (creatorNm.isNullOrBlank()) return emptyList()

        return try {
            client.get()
                .uri { uriBuilder ->
                    val builder = uriBuilder.path("/api/inner/users/autoComplete")
                    creatorNm.let { builder.queryParam("userIdNm", it) }
                    builder.build()
                }
                .retrieve()
                .awaitBody<List<BaseUserAutoCompleteResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun getDepartments(): List<BaseDepartmentResponse>? {
        return try {
            client.get()
                .uri("/api/inner/departments")
                .retrieve()
                .awaitBody<List<BaseDepartmentResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun findDepartmentById(departmentId: String?): BaseDepartmentResponse? {
        return try {
            val response = client.get()
                .uri("/api/inner/departments/{departmentId}", departmentId)
                .retrieve()
                .awaitBody<BaseDepartmentResponse>()
            response
        } catch (ex: WebClientResponseException.NotFound) {
            null
        } catch (ex: Exception) {
            null
        }
    }

    override suspend fun findDepartmentsByDeptTypeCd(deptTypeCd: String): List<BaseDepartmentResponse>? {
        if (deptTypeCd.isBlank()) return emptyList()
        return try {
            client.get()
                .uri { uriBuilder ->
                    uriBuilder
                        .path("/api/inner/departments/by-deptType")
                        .queryParam("deptTypeCd", deptTypeCd)
                        .build()
                }
                .retrieve()
                .awaitBody<List<BaseDepartmentResponse>>()
        } catch (ex: Exception) {
            log.error(ex) { "base-service 부서유형코드 조회 실패: deptTypeCd=$deptTypeCd" }
            null
        }
    }

    override suspend fun getDepartmentsByIds(deptCds: List<String>): List<BaseDepartmentResponse>? {
        if (deptCds.isEmpty()) return emptyList()
        return try {
            client.get()
                .uri { uriBuilder ->
                    uriBuilder
                        .path("/api/inner/departments/byDeptCds")
                        .queryParam("deptCds", deptCds.joinToString(","))
                        .build()
                }
                .retrieve()
                .awaitBody<List<BaseDepartmentResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    // ========== 시스템 코드 관련 메서드 ==========

    /**
     * 상위 코드별 하위 시스템 코드 목록 조회
     */
    override suspend fun getChildrenSystemCodes(cateCds: List<String>): Map<String, List<BaseSysCodeResponse>>? {
        return try {
            client.get()
                .uri { uriBuilder ->
                    uriBuilder
                        .path("/api/inner/system-codes/by-cates")
                        .queryParam("cateCds", cateCds.joinToString(","))
                        .build()
                }
                .retrieve()
                .awaitBody<Map<String, List<BaseSysCodeResponse>>>()
        } catch (ex: Exception) {
            null
        }
    }

    // ========== 첨부파일 관련 메서드 ==========

    /**
     * 첨부파일 상세 조회
     */
    override suspend fun getAttachedFile(attachedFileId: String): BaseAttachedFileResponse? {
        return try {
            client.get()
                .uri("/api/inner/attachements/{id}", attachedFileId)
                .retrieve()
                .awaitBody<BaseAttachedFileResponse>()
        } catch (ex: Exception) {
            null
        }
    }

    /**
     * 여러 첨부파일 조회
     */
    override suspend fun getAttachedFilesByIds(ids: List<String>): List<BaseAttachedFileResponse>? {
        return try {
            client.get()
                .uri { uriBuilder ->
                    uriBuilder
                        .path("/api/inner/attachements/byids")
                        .queryParam("ids", ids.joinToString(","))
                        .build()
                }
                .retrieve()
                .awaitBody<List<BaseAttachedFileResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    /**
     * 첨부파일 그룹 리스트로 파일 목록 조회
     */
    override suspend fun getAttachedFilesByGroupList(groupList: List<String>): List<AttachedFileGroupResponse>? {
        if (groupList.isEmpty()) return emptyList()
        return try {
            client.get()
                .uri { uriBuilder ->
                    uriBuilder
                        .path("/api/inner/attachments/group-list")
                        .queryParam("groupList", groupList.joinToString(","))
                        .build()
                }
                .retrieve()
                .awaitBody<List<AttachedFileGroupResponse>>()
        } catch (ex: Exception) {
            null
        }
    }

    /**
     * 첨부파일 그룹 ID로 파일 목록 조회
     */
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
        /**
         * 첨부파일 다운로드 (바이트 배열로 반환)
         */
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
            /**
             * 첨부파일 그룹 삭제 (논리적 삭제)
             */
            override suspend fun logicallyDeleteAttachedFileGroup(groupId: String) {
                try {
                    client.delete()
                        .uri("/api/inner/attachments/groups/{groupId}", groupId) // Corrected 'attachements' to 'attachments'
                        .retrieve()
                        .awaitBodilessEntity()
                } catch (ex: Exception) {
                    println("Error logically deleting attached file group $groupId from base-service: ${ex.message}")
                    throw ex
                }
            }

            /**
             * 승인라인 조회
             */
            override suspend fun getApprovalLine(
                userId: String,
                apprDocTypeCd: String
            ): List<BaseApprovalLineResponse>? {
                return try {
                    client.get()
                        .uri { uriBuilder ->
                            uriBuilder
                                .path("/api/inner/apprLine")
                                .queryParam("userId", userId)
                                .queryParam("apprDocTypeCd", apprDocTypeCd)
                                .queryParam("apprDocDtlNo", "1")
                                .build()
                        }
                        .retrieve()
                        .awaitBody<List<BaseApprovalLineResponse>>()
                } catch (ex: Exception) {
                    null
                }
            }

            override suspend fun isCtSyncEnabled(tableName: String, syncGroup: String): Boolean {
                return try {
                    client.get()
                        .uri { uriBuilder ->
                            uriBuilder.path("/api/inner/ct-sync/enabled")
                                .queryParam("tableName", tableName)
                                .queryParam("syncGroup", syncGroup)
                                .build()
                        }
                        .retrieve()
                        .awaitBody<Boolean>()
                } catch (ex: Exception) {
                    false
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

