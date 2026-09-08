package com.idrsys.ailis.exgateway.adapter.external

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.module.kotlin.jacksonObjectMapper
import com.idrsys.ailis.exgateway.application.dto.inner.*
import com.idrsys.ailis.exgateway.application.required.external.BaseServicePort
import com.idrsys.ailis.exgateway.domain.enums.AttachedFileType
import com.idrsys.ailis.exgateway.infrastructure.config.AppConfig
import com.idrsys.ailis.exgateway.shared.exception.ExternalServiceException
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.core.io.buffer.DataBuffer
import org.springframework.core.io.buffer.DataBufferUtils
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.client.MultipartBodyBuilder
import org.springframework.http.codec.multipart.FilePart
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.BodyInserters
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody
import org.springframework.web.reactive.function.client.awaitBodyOrNull
import reactor.core.publisher.Mono

private val logger = KotlinLogging.logger {}

@Component
class BaseServiceClient(
    webClientBuilder: WebClient.Builder,
    appConfig: AppConfig
) : BaseServicePort {
    private val objectMapper = jacksonObjectMapper()
    private val client: WebClient = run {
        val serviceEndpoint = appConfig.services.find { it.name == "base-service" }?.endPoint
            ?: throw IllegalStateException("base-service endpoint not found in configuration")
        webClientBuilder.baseUrl(serviceEndpoint).build()
    }

    private fun handleError(response: org.springframework.web.reactive.function.client.ClientResponse): Mono<Throwable> {
        return response.bodyToMono(String::class.java).flatMap { errorBody ->
            val message = parseErrorMessage(errorBody)
            Mono.error(ExternalServiceException(HttpStatus.valueOf(response.statusCode().value()), message))
        }
    }

    private fun parseErrorMessage(errorBody: String): String {
        return try {
            val node: JsonNode = objectMapper.readTree(errorBody)
            node.get("detail")?.asText()
                ?: node.get("message")?.asText()
                ?: node.get("error")?.asText()
                ?: errorBody
        } catch (e: Exception) {
            errorBody.takeIf { it.isNotBlank() } ?: "External service error"
        }
    }

    override suspend fun findDepartmentById(departmentId: String?): BaseDepartmentResponse? {
        return client.get()
            .uri("/api/inner/departments/{departmentId}", departmentId)
            .retrieve()
            .onStatus({ it.is4xxClientError && it != HttpStatus.NOT_FOUND }, ::handleError)
            .onStatus({ it.is5xxServerError }, ::handleError)
            .awaitBodyOrNull<BaseDepartmentResponse>()
    }

    override suspend fun findDepartmentByBzoffiCd(bzoffiCd: String): BaseDepartmentResponse? {
        return client.get()
            .uri { it.path("/api/inner/departments/byBzoffiCd").queryParam("bzoffiCd", bzoffiCd).build() }
            .retrieve()
            .onStatus({ it.is4xxClientError && it != HttpStatus.NOT_FOUND }, ::handleError)
            .onStatus({ it.is5xxServerError }, ::handleError)
            .awaitBodyOrNull<BaseDepartmentResponse>()
    }

    override suspend fun registerDepartment(command: DepartmentRegisterWrapper): BaseDepartmentResponse {
        return client.post()
            .uri("/api/inner/departments")
            .bodyValue(command)
            .retrieve()
            .onStatus({ it.isError }, ::handleError)
            .awaitBody<BaseDepartmentResponse>()
    }

    override suspend fun uploadFileToStorage(
        fileType: String,
        filePart: FilePart,
        pathParams: Map<String, String>?
    ): BaseStoredFileInfo {
        val bodyBuilder = MultipartBodyBuilder()
        bodyBuilder.part("file", filePart)
        pathParams?.forEach { (key, value) -> bodyBuilder.part(key, value) }

        val response = client.post()
            .uri("/api/attachements/upload/{fileType}", fileType)
            .body(BodyInserters.fromMultipartData(bodyBuilder.build()))
            .retrieve()
            .onStatus({ it.isError }) { resp ->
                resp.bodyToMono(String::class.java).flatMap { errorBody ->
                    val message = try {
                        val node: JsonNode = objectMapper.readTree(errorBody)
                        node.get("detail")?.asText() ?: node.get("message")?.asText() ?: errorBody
                    } catch (e: Exception) {
                        errorBody
                    }
                    Mono.error(ExternalServiceException(HttpStatus.valueOf(resp.statusCode().value()), message))
                }
            }
            .bodyToMono(JsonNode::class.java)
            .awaitSingle()

        return parseStoredFileInfo(response)
    }

    override suspend fun uploadFileToStorageWithPathParams(
        fileType: String,
        filePart: FilePart,
        pathParams: Map<String, String>
    ): BaseStoredFileInfo {
        val bodyBuilder = MultipartBodyBuilder()
        bodyBuilder.part("file", filePart)

        val response = client.post()
            .uri { builder ->
                builder.path("/api/attachements/upload/{fileType}")
                pathParams.forEach { (key, value) -> builder.queryParam(key, value) }
                builder.build(fileType)
            }
            .body(BodyInserters.fromMultipartData(bodyBuilder.build()))
            .retrieve()
            .onStatus({ it.isError }) { resp ->
                resp.bodyToMono(String::class.java).flatMap { errorBody ->
                    val message = try {
                        val node: JsonNode = objectMapper.readTree(errorBody)
                        node.get("detail")?.asText() ?: node.get("message")?.asText() ?: errorBody
                    } catch (e: Exception) {
                        errorBody
                    }
                    Mono.error(ExternalServiceException(HttpStatus.valueOf(resp.statusCode().value()), message))
                }
            }
            .bodyToMono(JsonNode::class.java)
            .awaitSingle()

        return parseStoredFileInfo(response)
    }

    private fun parseStoredFileInfo(response: JsonNode): BaseStoredFileInfo {
        return BaseStoredFileInfo(
            filePath = response.get("filePath")?.asText()
                ?: throw ExternalServiceException(HttpStatus.INTERNAL_SERVER_ERROR, "filePath not found in upload response"),
            orgFileName = response.get("orgFileName")?.asText()
                ?: throw ExternalServiceException(HttpStatus.INTERNAL_SERVER_ERROR, "orgFileName not found in upload response"),
            realFileName = response.get("realFileName")?.asText()
                ?: throw ExternalServiceException(HttpStatus.INTERNAL_SERVER_ERROR, "realFileName not found in upload response"),
            fileExtension = response.get("fileExtension")?.asText(null),
            fileSize = response.get("fileSize")?.asLong()
                ?: throw ExternalServiceException(HttpStatus.INTERNAL_SERVER_ERROR, "fileSize not found in upload response"),
            mimeType = response.get("mimeType")?.asText(null)
        )
    }

    override suspend fun createOrAddToFileGroup(
        existingGrupId: String?,
        fileInfo: BaseStoredFileInfo,
        fileType: String,
        updater: String
    ): String {
        val requestBody = BaseFileGroupSaveRequest(
            attachedFileGroupId = existingGrupId,
            newFiles = listOf(
                BaseFileSaveRequest(
                    uploadType = fileType,
                    filePath = fileInfo.filePath,
                    orgFileName = fileInfo.orgFileName,
                    realFileName = fileInfo.realFileName,
                    fileExtension = fileInfo.fileExtension,
                    fileSize = fileInfo.fileSize,
                    mimeType = fileInfo.mimeType
                )
            ),
            updater = updater
        )

        val response = client.post()
            .uri("/api/inner/attachements")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .retrieve()
            .onStatus({ it.isError }) { resp ->
                resp.bodyToMono(String::class.java).flatMap { errorBody ->
                    val message = try {
                        val node: JsonNode = objectMapper.readTree(errorBody)
                        node.get("detail")?.asText() ?: node.get("message")?.asText() ?: errorBody
                    } catch (e: Exception) {
                        errorBody
                    }
                    Mono.error(ExternalServiceException(HttpStatus.valueOf(resp.statusCode().value()), message))
                }
            }
            .bodyToMono(JsonNode::class.java)
            .awaitSingle()

        return response.get("attachedFileGroupId")?.asText()
            ?: throw ExternalServiceException(HttpStatus.INTERNAL_SERVER_ERROR, "attachedFileGroupId not found in file group response")
    }

    override suspend fun getFilesByGroupId(grupId: String): List<BaseAttachedFileInfo> {
        return try {
            val response = client.get()
                .uri("/api/attachements/by-groupid/{groupId}", grupId)
                .retrieve()
                .bodyToMono(JsonNode::class.java)
                .awaitSingle()

            if (response == null || !response.isArray) return emptyList()

            response.mapNotNull { node ->
                val id = node.get("attachedFileId")?.asText(null) ?: return@mapNotNull null
                val filePath = node.get("filePath")?.asText(null) ?: return@mapNotNull null
                val fileName = node.get("fileName")?.asText(null) ?: return@mapNotNull null
                val orgFileName = node.get("orgFileName")?.asText(null) ?: return@mapNotNull null
                val fileExtension = node.get("fileExtension")?.asText(null)
                val fileType = node.get("fileType")?.asText(null)
                BaseAttachedFileInfo(
                    attachedFileId = id,
                    filePath = filePath,
                    fileName = fileName,
                    orgFileName = orgFileName,
                    fileExtension = fileExtension,
                    fileType = fileType
                )
            }
        } catch (ex: Exception) {
            logger.warn(ex) { "Failed to get files by groupId=$grupId" }
            emptyList()
        }
    }

    override suspend fun getFileByGroupIdAndType(groupId: String, type: AttachedFileType): AttachedFile? {
        return client.get()
            .uri("/api/inner/attachments/group/{groupId}/type/{type}", groupId, type.name)
            .retrieve()
            .onStatus({ it.isError }) { response ->
                response.bodyToMono(String::class.java).flatMap { errorBody ->
                    Mono.error(ExternalServiceException(HttpStatus.valueOf(response.statusCode().value()), parseErrorMessage(errorBody)))
                }
            }
            .awaitBodyOrNull<AttachedFile>()
    }

    override suspend fun downloadFile(fileId: String): Pair<String, ByteArray> {
        return client.get()
            .uri("/api/inner/attachments/download/{id}", fileId)
            .accept(MediaType.APPLICATION_OCTET_STREAM)
            .exchangeToMono { response ->
                if (response.statusCode().isError) {
                    response.bodyToMono(String::class.java)
                        .switchIfEmpty(Mono.just(""))
                        .flatMap { body ->
                            Mono.error(ExternalServiceException(HttpStatus.valueOf(response.statusCode().value()), parseErrorMessage(body)))
                        }
                } else {
                    val orgFileName = response.headers().asHttpHeaders().contentDisposition.filename ?: fileId
                    response.bodyToFlux(DataBuffer::class.java)
                        .let { DataBufferUtils.join(it) }
                        .switchIfEmpty(Mono.error(ExternalServiceException(HttpStatus.INTERNAL_SERVER_ERROR, "base-service로부터 빈 파일 응답을 받았습니다: $fileId")))
                        .map { buffer ->
                            val bytes = ByteArray(buffer.readableByteCount())
                            buffer.read(bytes)
                            DataBufferUtils.release(buffer)
                            Pair(orgFileName, bytes)
                        }
                }
            }
            .awaitSingle()
    }

    override suspend fun deleteFile(fileId: String, updater: String) {
        client.delete()
            .uri("/api/inner/attachements/{id}?updater={updater}", fileId, updater)
            .retrieve()
            .onStatus({ it.isError }) { resp ->
                resp.bodyToMono(String::class.java).flatMap { errorBody ->
                    val message = try {
                        val node: JsonNode = objectMapper.readTree(errorBody)
                        node.get("detail")?.asText() ?: node.get("message")?.asText() ?: errorBody
                    } catch (e: Exception) {
                        errorBody
                    }
                    Mono.error(ExternalServiceException(HttpStatus.valueOf(resp.statusCode().value()), message))
                }
            }
            .awaitBodyOrNull<Unit>()
    }
}
